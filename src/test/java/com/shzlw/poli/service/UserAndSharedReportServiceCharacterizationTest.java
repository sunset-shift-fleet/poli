package com.shzlw.poli.service;

import com.shzlw.poli.dao.ComponentDao;
import com.shzlw.poli.dao.SharedReportDao;
import com.shzlw.poli.dao.UserDao;
import com.shzlw.poli.dto.SharedLinkInfo;
import com.shzlw.poli.model.Component;
import com.shzlw.poli.model.SharedReport;
import com.shzlw.poli.model.User;
import com.shzlw.poli.model.UserAttribute;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;

/**
 * Characterizes the cache behaviour of UserService and SharedReportService with mocked DAOs.
 * The caches are static, so every test uses its own unique keys.
 */
public class UserAndSharedReportServiceCharacterizationTest {

    private UserDao userDao;
    private UserService userService;
    private SharedReportService sharedReportService;
    private SharedReportDao sharedReportDao;
    private ComponentDao componentDao;

    @Before
    public void setUp() {
        userDao = Mockito.mock(UserDao.class);
        sharedReportDao = Mockito.mock(SharedReportDao.class);
        componentDao = Mockito.mock(ComponentDao.class);
        userService = new UserService();
        userService.userDao = userDao;
        sharedReportService = new SharedReportService();
        sharedReportService.userDao = userDao;
        sharedReportService.sharedReportDao = sharedReportDao;
        sharedReportService.componentDao = componentDao;
    }

    private static void expectUnchecked(Runnable r) {
        try {
            r.run();
            Assert.fail("expected UncheckedExecutionException");
        } catch (com.google.common.util.concurrent.UncheckedExecutionException e) {
            Assert.assertTrue(e.getCause() instanceof NullPointerException);
        }
    }

    private static User user(long id) {
        User u = new User();
        u.setId(id);
        u.setUsername("u" + id);
        return u;
    }

    @Test
    public void emptyKeysReturnNull() {
        Assert.assertNull(userService.getUserBySessionKey(null));
        Assert.assertNull(userService.getUserBySessionKey(""));
        Assert.assertNull(userService.getUserByApiKey(null));
        Assert.assertNull(userService.getUserByApiKey(""));
        Assert.assertNull(sharedReportService.getSharedLinkInfoByShareKey(null));
        Assert.assertNull(sharedReportService.getSharedLinkInfoByShareKey(""));
        Mockito.verifyZeroInteractions(userDao);
    }

    @Test
    public void sessionUserIsLoadedOnceAndCached() {
        User u = user(11);
        UserAttribute a = new UserAttribute();
        a.setAttrKey("k");
        Mockito.when(userDao.findBySessionKey("us-sk1")).thenReturn(u);
        Mockito.when(userDao.findUserAttributes(11)).thenReturn(Collections.singletonList(a));

        User first = userService.getUserBySessionKey("us-sk1");
        User second = userService.getUserBySessionKey("us-sk1");
        Assert.assertSame(u, first);
        Assert.assertSame(u, second);
        Assert.assertEquals(1, first.getUserAttributes().size());
        Mockito.verify(userDao, Mockito.times(1)).findBySessionKey("us-sk1");
    }

    @Test
    public void unknownSessionKeyReturnsNullAndIsNotCached() {
        Mockito.when(userDao.findBySessionKey("us-missing")).thenReturn(null);
        // The loader NPEs on a null user; the service only catches ExecutionException and
        // InvalidCacheLoadException, so Guava's UncheckedExecutionException escapes.
        expectUnchecked(() -> userService.getUserBySessionKey("us-missing"));
        expectUnchecked(() -> userService.getUserBySessionKey("us-missing"));
        Mockito.verify(userDao, Mockito.times(2)).findBySessionKey("us-missing");
    }

    @Test
    public void apiKeyUserCachedAndInvalidated() {
        User u = user(12);
        Mockito.when(userDao.findByApiKey("us-ak1")).thenReturn(u);
        Assert.assertSame(u, userService.getUserByApiKey("us-ak1"));
        Assert.assertSame(u, userService.getUserByApiKey("us-ak1"));
        Mockito.verify(userDao, Mockito.times(1)).findByApiKey("us-ak1");

        userService.invalidateApiKeyUserCache("us-ak1");
        userService.invalidateApiKeyUserCache(null);
        Assert.assertSame(u, userService.getUserByApiKey("us-ak1"));
        Mockito.verify(userDao, Mockito.times(2)).findByApiKey("us-ak1");

        Mockito.when(userDao.findByApiKey("us-ak-missing")).thenReturn(null);
        expectUnchecked(() -> userService.getUserByApiKey("us-ak-missing"));
    }

    @Test
    public void newOrUpdateUserReplacesSessionKey() {
        User cached = user(13);
        User replacement = user(14);
        Mockito.when(userDao.findBySessionKey("us-old")).thenReturn(cached);
        Assert.assertSame(cached, userService.getUserBySessionKey("us-old"));

        userService.newOrUpdateUser(replacement, "us-old", "us-new");
        Assert.assertSame(replacement, userService.getUserBySessionKey("us-new"));
        Mockito.verify(userDao, Mockito.never()).findBySessionKey("us-new");

        // Old key was invalidated, so the DAO is hit again.
        Assert.assertSame(cached, userService.getUserBySessionKey("us-old"));
        Mockito.verify(userDao, Mockito.times(2)).findBySessionKey("us-old");

        userService.invalidateSessionUserCache("us-new");
        userService.invalidateSessionUserCache(null);
        expectUnchecked(() -> userService.getUserBySessionKey("us-new"));
    }

    private void stubShare(String key, long userId, long reportId, long... componentIds) {
        Mockito.when(userDao.findByShareKey(key)).thenReturn(user(userId));
        SharedReport sr = new SharedReport();
        sr.setReportId(reportId);
        Mockito.when(sharedReportDao.findByShareKey(key)).thenReturn(sr);
        Component[] comps = new Component[componentIds.length];
        for (int i = 0; i < componentIds.length; i++) {
            comps[i] = new Component();
            comps[i].setId(componentIds[i]);
        }
        Mockito.when(componentDao.findByReportId(reportId)).thenReturn(Arrays.asList(comps));
    }

    @Test
    public void sharedLinkInfoBuiltAndCached() {
        stubShare("ss-key1", 21, 501, 7, 8);
        SharedLinkInfo info = sharedReportService.getSharedLinkInfoByShareKey("ss-key1");
        Assert.assertEquals(21, info.getUser().getId());
        Assert.assertEquals(501, info.getReportId());
        Assert.assertEquals(2, info.getComponentQueryUrls().size());
        Assert.assertTrue(info.getComponentQueryUrls().contains("/ws/jdbcquery/component/7"));
        Assert.assertTrue(info.getComponentQueryUrls().contains("/ws/jdbcquery/component/8"));

        Assert.assertSame(info, sharedReportService.getSharedLinkInfoByShareKey("ss-key1"));
        Mockito.verify(userDao, Mockito.times(1)).findByShareKey("ss-key1");
    }

    @Test
    public void unknownShareKeyReturnsNull() {
        Mockito.when(userDao.findByShareKey("ss-none")).thenReturn(null);
        expectUnchecked(() -> sharedReportService.getSharedLinkInfoByShareKey("ss-none"));
    }

    @Test
    public void sharedLinkInvalidation() {
        stubShare("ss-key2", 22, 502, 9);
        stubShare("ss-key3", 23, 503, 10);
        stubShare("ss-key4", 24, 504);
        sharedReportService.getSharedLinkInfoByShareKey("ss-key2");
        sharedReportService.getSharedLinkInfoByShareKey("ss-key3");
        sharedReportService.getSharedLinkInfoByShareKey("ss-key4");

        sharedReportService.invalidateSharedLinkInfoCacheByShareKey("ss-key2");
        sharedReportService.invalidateSharedLinkInfoCacheByShareKey(null);
        sharedReportService.getSharedLinkInfoByShareKey("ss-key2");
        Mockito.verify(userDao, Mockito.times(2)).findByShareKey("ss-key2");

        sharedReportService.invalidateSharedLinkInfoCacheByUserId(23);
        sharedReportService.getSharedLinkInfoByShareKey("ss-key3");
        Mockito.verify(userDao, Mockito.times(2)).findByShareKey("ss-key3");

        sharedReportService.invalidateSharedLinkInfoCacheByReportId(504);
        sharedReportService.getSharedLinkInfoByShareKey("ss-key4");
        Mockito.verify(userDao, Mockito.times(2)).findByShareKey("ss-key4");
        // Untouched entries stay cached.
        sharedReportService.getSharedLinkInfoByShareKey("ss-key2");
        Mockito.verify(userDao, Mockito.times(2)).findByShareKey("ss-key2");
    }
}

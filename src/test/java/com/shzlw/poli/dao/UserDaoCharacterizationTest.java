package com.shzlw.poli.dao;

import com.shzlw.poli.model.User;
import com.shzlw.poli.model.UserAttribute;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations="classpath:application-test.properties")
@Sql(scripts = "classpath:schema-sqlite.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class UserDaoCharacterizationTest {

    @Autowired
    UserDao userDao;

    @Test
    public void adminLookup() {
        User u = userDao.findByUsernameAndPassword("admin", "adminadmin");
        Assert.assertNotNull(u);
        Assert.assertEquals("admin", u.getUsername());
        Assert.assertEquals("admin", u.getSysRole());
        Assert.assertNull(u.getPassword());
        Assert.assertNull(userDao.findByUsernameAndPassword("admin", "wrong"));
        Assert.assertNull(userDao.findByUsernameAndTempPassword("admin", "adminadmin"));
        Assert.assertNull(userDao.findById(987654));
        Assert.assertNull(userDao.findBySessionKey("nokey"));
        Assert.assertNull(userDao.findByApiKey("nokey"));
        Assert.assertNull(userDao.findByShareKey("nokey"));
        Assert.assertNull(userDao.findAccount(987654));
        Assert.assertNull(userDao.findAccountBySessionKey("nokey"));
    }

    @Test
    public void insertAndLookup() {
        long id = userDao.insertUser("u1", "n1", "t1", "viewer");
        Assert.assertTrue(id > 0);

        Assert.assertNull(userDao.findByUsernameAndPassword("u1", "t1"));
        User byTemp = userDao.findByUsernameAndTempPassword("u1", "t1");
        Assert.assertNotNull(byTemp);
        Assert.assertEquals(id, byTemp.getId());
        Assert.assertEquals("n1", byTemp.getName());
        Assert.assertEquals("viewer", byTemp.getSysRole());

        Assert.assertEquals(1, userDao.updateTempPassword(id, "newpass"));
        Assert.assertNull(userDao.findByUsernameAndTempPassword("u1", "t1"));
        Assert.assertNotNull(userDao.findByUsernameAndPassword("u1", "newpass"));

        Assert.assertEquals(1, userDao.updateSessionKey(id, "sk1"));
        User bySession = userDao.findBySessionKey("sk1");
        Assert.assertEquals(id, bySession.getId());
        Assert.assertNull(bySession.getSessionKey());

        Assert.assertEquals(1, userDao.updateApiKey(id, "ak1"));
        User byApi = userDao.findByApiKey("ak1");
        Assert.assertEquals(id, byApi.getId());
        Assert.assertEquals("sk1", byApi.getSessionKey());

        User account = userDao.findAccount(id);
        Assert.assertEquals("ak1", account.getApiKey());
        Assert.assertEquals("ak1", userDao.findAccountBySessionKey("sk1").getApiKey());
    }

    @Test
    public void listsAndGroups() {
        long viewer = userDao.insertUser("v1", "v", "t", "viewer");
        long dev = userDao.insertUser("d1", "d", "t", "developer");

        List<User> nonAdmin = userDao.findNonAdminUsers(0);
        Assert.assertEquals(2, nonAdmin.size());
        Assert.assertEquals(1, userDao.findNonAdminUsers(viewer).size());

        List<User> viewers = userDao.findViewerUsers(0);
        Assert.assertEquals(1, viewers.size());
        Assert.assertEquals(viewer, viewers.get(0).getId());
        Assert.assertTrue(userDao.findViewerUsers(viewer).isEmpty());

        Assert.assertTrue(userDao.findUserGroups(dev).isEmpty());
        userDao.insertUserGroups(dev, Collections.emptyList());
        Assert.assertTrue(userDao.findUserGroups(dev).isEmpty());
        Assert.assertEquals(1, userDao.deleteUserGroups(dev) + 1);
    }

    @Test
    public void attributesUpdateDelete() {
        long id = userDao.insertUser("a1", "n", "t", "viewer");

        UserAttribute a = new UserAttribute();
        a.setAttrKey("k");
        a.setAttrValue("v");
        userDao.insertUserAttributes(id, Arrays.asList(a));
        List<UserAttribute> attrs = userDao.findUserAttributes(id);
        Assert.assertEquals(1, attrs.size());
        Assert.assertEquals("k", attrs.get(0).getAttrKey());
        Assert.assertEquals("v", attrs.get(0).getAttrValue());
        Assert.assertEquals(1, userDao.deleteUserAttributes(id));

        User u = new User();
        u.setId(id);
        u.setUsername("a2");
        u.setName("n2");
        u.setSysRole("developer");
        Assert.assertEquals(1, userDao.updateUser(u));
        Assert.assertEquals("a2", userDao.findById(id).getUsername());
        Assert.assertEquals("developer", userDao.findById(id).getSysRole());

        u.setTempPassword("tp");
        Assert.assertEquals(1, userDao.updateUser(u));
        Assert.assertNotNull(userDao.findByUsernameAndTempPassword("a2", "tp"));

        Assert.assertEquals(1, userDao.updateUserAccount(id, "n3", null));
        Assert.assertEquals("n3", userDao.findById(id).getName());
        Assert.assertEquals(1, userDao.updateUserAccount(id, "n4", "pw"));
        Assert.assertNotNull(userDao.findByUsernameAndPassword("a2", "pw"));

        Assert.assertEquals(1, userDao.deleteUser(id));
        Assert.assertNull(userDao.findById(id));
        Assert.assertEquals(0, userDao.deleteUser(id));
    }
}

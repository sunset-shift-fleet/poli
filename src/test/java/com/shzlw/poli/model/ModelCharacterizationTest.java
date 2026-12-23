package com.shzlw.poli.model;

import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;

public class ModelCharacterizationTest {

    private User user(long id, String username, String role) {
        User u = new User();
        u.setId(id);
        u.setUsername(username);
        u.setSysRole(role);
        return u;
    }

    @Test
    public void testUserDefaults() {
        User u = new User();
        Assert.assertEquals(0L, u.getId());
        Assert.assertNull(u.getUsername());
        Assert.assertTrue(u.getUserGroups().isEmpty());
        Assert.assertTrue(u.getUserAttributes().isEmpty());
    }

    @Test
    public void testUserSetters() {
        User u = user(1, "a", "admin");
        u.setName("n");
        u.setApiKey("k");
        u.setSessionKey("s");
        u.setTempPassword("t");
        u.setUserGroups(Arrays.asList(1L, 2L));
        Assert.assertEquals("n", u.getName());
        Assert.assertEquals("k", u.getApiKey());
        Assert.assertEquals("s", u.getSessionKey());
        Assert.assertEquals("t", u.getTempPassword());
        Assert.assertEquals(Arrays.asList(1L, 2L), u.getUserGroups());
    }

    @Test
    public void testUserEqualsHashCode() {
        User a = user(1, "a", "admin");
        User b = user(1, "a", "admin");
        Assert.assertEquals(a, b);
        Assert.assertEquals(a.hashCode(), b.hashCode());
        Assert.assertNotEquals(a, user(2, "a", "admin"));
        Assert.assertNotEquals(a, user(1, "b", "admin"));
        Assert.assertNotEquals(a, user(1, "a", "viewer"));
        Assert.assertNotEquals(a, null);
        Assert.assertNotEquals(a, "a");
    }

    @Test(expected = NullPointerException.class)
    public void testUserEqualsNullUsernameThrows() {
        // Possible bug: equals() dereferences username/sysRole without null checks.
        new User().equals(new User());
    }

    @Test
    public void testSavedQuery() {
        SavedQuery q = new SavedQuery();
        q.setId(1);
        q.setName("n");
        q.setSqlQuery("select 1");
        q.setJdbcDataSourceId(2);
        q.setEndpointName("e");
        q.setEndpointAccessCode("c");
        Assert.assertEquals(1, q.getId());
        Assert.assertEquals("n", q.getName());
        Assert.assertEquals("select 1", q.getSqlQuery());
        Assert.assertEquals(2, q.getJdbcDataSourceId());
        Assert.assertEquals("e", q.getEndpointName());
        Assert.assertEquals("c", q.getEndpointAccessCode());
        Assert.assertEquals("datasource_id", SavedQuery.DATASOURCE_ID);
    }
}

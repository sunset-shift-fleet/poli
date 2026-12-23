package com.shzlw.poli.filter;

import org.junit.Assert;
import org.junit.Test;

public class AuthFilterHelperTest {

    @Test
    public void testValidateViewer() {
        Assert.assertTrue(AuthFilterHelper.validateViewer("GET", "/ws/reports"));
        Assert.assertTrue(AuthFilterHelper.validateViewer("GET", "/ws/reports/1"));
        Assert.assertTrue(AuthFilterHelper.validateViewer("GET", "/ws/components/report/3"));
        Assert.assertTrue(AuthFilterHelper.validateViewer("PUT", "/ws/users/account"));
        Assert.assertTrue(AuthFilterHelper.validateViewer("POST", "/ws/jdbcquery/component"));
        Assert.assertTrue(AuthFilterHelper.validateViewer("POST", "/ws/reports/favourite"));
        Assert.assertTrue(AuthFilterHelper.validateViewer("DELETE", "/ws/cannedreports/2"));
        Assert.assertFalse(AuthFilterHelper.validateViewer("DELETE", "/ws/reports/2"));
        Assert.assertFalse(AuthFilterHelper.validateViewer("GET", "/ws/users"));
        Assert.assertFalse(AuthFilterHelper.validateViewer("PATCH", "/ws/reports"));
        Assert.assertFalse(AuthFilterHelper.validateViewer("GET", null));
        Assert.assertFalse(AuthFilterHelper.validateViewer(null, "/ws/reports"));
    }

    @Test
    public void testValidateByApiKey() {
        Assert.assertTrue(AuthFilterHelper.validateByApiKey("GET", "/ws/reports"));
        Assert.assertTrue(AuthFilterHelper.validateByApiKey("GET", "/ws/cannedreports/1"));
        Assert.assertTrue(AuthFilterHelper.validateByApiKey("POST", "/ws/jdbcquery/component"));
        Assert.assertFalse(AuthFilterHelper.validateByApiKey("POST", "/ws/jdbcquery"));
        Assert.assertFalse(AuthFilterHelper.validateByApiKey("PUT", "/ws/users/account"));
        Assert.assertFalse(AuthFilterHelper.validateByApiKey("DELETE", "/ws/cannedreports"));
        Assert.assertFalse(AuthFilterHelper.validateByApiKey("GET", null));
    }
}

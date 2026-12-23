package com.shzlw.poli.util;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import javax.servlet.http.Cookie;

public class HttpUtilsTest {

    @Test
    public void testGetSessionKey() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        Assert.assertNull(HttpUtils.getSessionKey(req));
        req.setCookies(new Cookie("other", "x"));
        Assert.assertNull(HttpUtils.getSessionKey(req));
        req.setCookies(new Cookie("other", "x"), new Cookie(Constants.SESSION_KEY, "abc"));
        Assert.assertEquals("abc", HttpUtils.getSessionKey(req));
    }

    @Test
    public void testGetIpAddress() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("10.0.0.1");
        Assert.assertEquals("10.0.0.1", HttpUtils.getIpAddress(req));
        req.addHeader("X-FORWARDED-FOR", "1.2.3.4");
        Assert.assertEquals("1.2.3.4", HttpUtils.getIpAddress(req));
    }
}

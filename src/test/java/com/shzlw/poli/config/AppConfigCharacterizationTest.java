package com.shzlw.poli.config;

import okhttp3.OkHttpClient;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

public class AppConfigCharacterizationTest {

    @Test
    public void testOkHttpClientTimeouts() {
        OkHttpClient c = new AppConfig().okHttpClient();
        Assert.assertEquals(30000, c.connectTimeoutMillis());
        Assert.assertEquals(30000, c.readTimeoutMillis());
        Assert.assertEquals(30000, c.writeTimeoutMillis());
    }

    @Test
    public void testAuthFilterRegistry() {
        FilterRegistrationBean r = new AppConfig().authFilterRegistry();
        Assert.assertTrue(r.isEnabled());
        Assert.assertTrue(r.isAsyncSupported());
        Assert.assertEquals(1, r.getUrlPatterns().size());
        Assert.assertTrue(r.getUrlPatterns().contains("/*"));
    }
}

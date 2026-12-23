package com.shzlw.poli.config;

import org.junit.Assert;
import org.junit.Test;

public class AppPropertiesTest {

    @Test
    public void testDefaults() {
        AppProperties p = new AppProperties();
        Assert.assertEquals(Integer.valueOf(50), p.getDatasourceMaximumPoolSize());
        Assert.assertEquals(Integer.valueOf(1000), p.getMaximumQueryRecords());
        Assert.assertEquals("en", p.getLocaleLanguage());
        Assert.assertEquals(Boolean.FALSE, p.getAllowMultipleQueryStatements());
        Assert.assertNull(p.getExportServerUrl());
    }

    @Test
    public void testSetters() {
        AppProperties p = new AppProperties();
        p.setDatasourceMaximumPoolSize(5);
        p.setMaximumQueryRecords(7);
        p.setLocaleLanguage("fr");
        p.setAllowMultipleQueryStatements(true);
        p.setExportServerUrl("http://export");
        Assert.assertEquals(Integer.valueOf(5), p.getDatasourceMaximumPoolSize());
        Assert.assertEquals(Integer.valueOf(7), p.getMaximumQueryRecords());
        Assert.assertEquals("fr", p.getLocaleLanguage());
        Assert.assertEquals(Boolean.TRUE, p.getAllowMultipleQueryStatements());
        Assert.assertEquals("http://export", p.getExportServerUrl());
    }
}

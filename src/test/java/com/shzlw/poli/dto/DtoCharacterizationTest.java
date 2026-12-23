package com.shzlw.poli.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;

public class DtoCharacterizationTest {

    @Test
    public void testQueryResultOfError() {
        QueryResult r = QueryResult.ofError("boom");
        Assert.assertEquals("boom", r.getError());
        Assert.assertEquals("[]", r.getData());
        Assert.assertTrue(r.getColumns().isEmpty());
    }

    @Test
    public void testQueryResultOfData() {
        QueryResult r = QueryResult.ofData("[{\"a\":1}]", new ArrayList<Column>());
        Assert.assertNull(r.getError());
        Assert.assertEquals("[{\"a\":1}]", r.getData());
        Assert.assertEquals("[]", QueryResult.ofData("", new ArrayList<Column>()).getData());
        Assert.assertEquals("[]", QueryResult.ofData(null, new ArrayList<Column>()).getData());
    }

    @Test
    public void testLoginResponse() {
        LoginResponse e = LoginResponse.ofError("bad");
        Assert.assertEquals("bad", e.getError());
        Assert.assertNull(e.getUsername());
        Assert.assertFalse(e.isTempPassword());
        LoginResponse s = LoginResponse.ofSuccess("u", "admin", true);
        Assert.assertEquals("u", s.getUsername());
        Assert.assertEquals("admin", s.getSysRole());
        Assert.assertTrue(s.isTempPassword());
        Assert.assertNull(s.getError());
        Assert.assertEquals("LoginResponse{username='u', sysRole='admin', error='null', isTempPassword=true}", s.toString());
    }

    @Test
    public void testExportRequest() {
        ExportRequest r = new ExportRequest(3L, "rep", "key", 10, 20);
        Assert.assertEquals(3L, r.getReportId());
        Assert.assertEquals("rep", r.getReportName());
        Assert.assertEquals("key", r.getSessionKey());
        Assert.assertEquals(10, r.getWidth());
        Assert.assertEquals(20, r.getHeight());
        r.setReportId(4L);
        r.setSessionKey("k2");
        Assert.assertEquals(4L, r.getReportId());
        Assert.assertEquals("k2", r.getSessionKey());
    }

    @Test
    public void testFilterParameter() {
        FilterParameter p = new FilterParameter();
        p.setType("slicer");
        p.setParam("p");
        p.setValue("v");
        p.setRemark("r");
        Assert.assertEquals("slicer", p.getType());
        Assert.assertEquals("p", p.getParam());
        Assert.assertEquals("v", p.getValue());
        Assert.assertEquals("r", p.getRemark());
        Assert.assertEquals("FilterParameter{type='slicer', param='p', value='v'}", p.toString());
    }

    @Test
    public void testFilterParameterJsonRawValue() throws Exception {
        FilterParameter p = new FilterParameter();
        p.setParam("p");
        p.setValue("[1,2]");
        String json = new ObjectMapper().writeValueAsString(p);
        Assert.assertTrue(json.contains("\"value\":[1,2]"));
    }

    @Test
    public void testSharedReportRow() {
        SharedReportRow row = new SharedReportRow();
        row.setReportName("r");
        row.setCreatedBy("c");
        row.setCreateDateTime("2020-01-01");
        row.setExpirationDate("2020-02-01");
        Assert.assertEquals("r", row.getReportName());
        Assert.assertEquals("c", row.getCreatedBy());
        Assert.assertEquals("2020-01-01", row.getCreateDateTime());
        Assert.assertEquals("2020-02-01", row.getExpirationDate());
        Assert.assertEquals("report_name", SharedReportRow.REPORT_NAME);
        Assert.assertEquals("created_by", SharedReportRow.CREATED_BY);
    }
}

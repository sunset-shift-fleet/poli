package com.shzlw.poli.rest.api;

import com.shzlw.poli.dao.SavedQueryDao;
import com.shzlw.poli.dto.QueryResult;
import com.shzlw.poli.model.SavedQuery;
import com.shzlw.poli.service.AuditLogService;
import com.shzlw.poli.service.JdbcDataSourceService;
import com.shzlw.poli.service.JdbcQueryService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;

import javax.sql.DataSource;

public class SavedQueryEndpointWsCharacterizationTest {

    private SavedQueryEndpointWs ws;
    private SavedQueryDao dao;
    private JdbcDataSourceService dsService;
    private JdbcQueryService queryService;
    private DataSource ds;
    private final MockHttpServletRequest req = new MockHttpServletRequest();

    @Before
    public void setUp() {
        ws = new SavedQueryEndpointWs();
        dao = Mockito.mock(SavedQueryDao.class);
        dsService = Mockito.mock(JdbcDataSourceService.class);
        queryService = Mockito.mock(JdbcQueryService.class);
        ds = Mockito.mock(DataSource.class);
        ReflectionTestUtils.setField(ws, "savedQueryDao", dao);
        ReflectionTestUtils.setField(ws, "jdbcDataSourceService", dsService);
        ReflectionTestUtils.setField(ws, "jdbcQueryService", queryService);
        ReflectionTestUtils.setField(ws, "auditLogService", Mockito.mock(AuditLogService.class));
    }

    private SavedQuery query(String code) {
        SavedQuery q = new SavedQuery();
        q.setJdbcDataSourceId(5L);
        q.setSqlQuery("select 1");
        q.setEndpointAccessCode(code);
        return q;
    }

    @Test
    public void testNotFound() {
        ResponseEntity<String> r = ws.getSavedQuery("n", "", "", req);
        Assert.assertEquals(HttpStatus.NOT_FOUND, r.getStatusCode());
        Assert.assertNull(r.getBody());
    }

    @Test
    public void testWrongAccessCode() {
        Mockito.when(dao.findByEndpointName("n")).thenReturn(query("secret"));
        Assert.assertEquals(HttpStatus.UNAUTHORIZED, ws.getSavedQuery("n", "bad", "", req).getStatusCode());
    }

    @Test
    public void testNoDataSource() {
        Mockito.when(dao.findByEndpointName("n")).thenReturn(query("secret"));
        Assert.assertEquals(HttpStatus.NOT_FOUND, ws.getSavedQuery("n", "secret", "", req).getStatusCode());
    }

    @Test
    public void testSuccessAndError() {
        Mockito.when(dao.findByEndpointName("n")).thenReturn(query(""));
        Mockito.when(dsService.getDataSource(5L)).thenReturn(ds);
        QueryResult ok = QueryResult.ofData("[1]", new java.util.ArrayList<>());
        Mockito.when(queryService.executeQuery(ds, "select 1", "json")).thenReturn(ok);
        ResponseEntity<String> r = ws.getSavedQuery("n", "anything", "json", req);
        Assert.assertEquals(HttpStatus.OK, r.getStatusCode());
        Assert.assertEquals("[1]", r.getBody());

        QueryResult bad = QueryResult.ofError("boom");
        Mockito.when(queryService.executeQuery(ds, "select 1", "csv")).thenReturn(bad);
        r = ws.getSavedQuery("n", "", "csv", req);
        Assert.assertEquals(HttpStatus.BAD_REQUEST, r.getStatusCode());
        Assert.assertEquals("boom", r.getBody());
    }
}

package com.shzlw.poli.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shzlw.poli.config.AppProperties;
import com.shzlw.poli.dto.FilterParameter;
import com.shzlw.poli.dto.QueryResult;
import com.shzlw.poli.dto.Table;
import com.shzlw.poli.util.Constants;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Characterizes JdbcQueryService against an in-memory SQLite database.
 */
public class JdbcQueryServiceCharacterizationTest {

    private JdbcQueryService service;
    private AppProperties props;
    private SingleConnectionDataSource ds;

    @Before
    public void setUp() throws Exception {
        props = new AppProperties();
        service = new JdbcQueryService();
        service.mapper = new ObjectMapper();
        service.appProperties = props;
        service.init();

        ds = new SingleConnectionDataSource("jdbc:sqlite::memory:", true);
        ds.setDriverClassName("org.sqlite.JDBC");
        JdbcTemplate jt = new JdbcTemplate(ds);
        jt.execute("CREATE TABLE t (id INTEGER, name VARCHAR(20), score REAL)");
        jt.execute("INSERT INTO t VALUES (1, 'a', 1.5)");
        jt.execute("INSERT INTO t VALUES (2, 'b', 2.5)");
        jt.execute("INSERT INTO t VALUES (3, 'c', 3.5)");
    }

    @After
    public void tearDown() {
        ds.destroy();
    }

    private static FilterParameter param(String type, String name, String value, String remark) {
        FilterParameter p = new FilterParameter();
        p.setType(type);
        p.setParam(name);
        p.setValue(value);
        p.setRemark(remark);
        return p;
    }

    @Test
    public void pingSuccessAndError() {
        Assert.assertEquals(Constants.SUCCESS, service.ping(ds, "SELECT 1"));
        String err = service.ping(ds, "SELECT * FROM missing_table");
        Assert.assertTrue(err.startsWith("ERROR: "));
        Assert.assertTrue(err.contains("missing_table"));
    }

    @Test
    public void getSchemaListsTableAndColumns() {
        List<Table> tables = service.getSchema(ds);
        Table found = null;
        for (Table t : tables) {
            if ("t".equals(t.getName())) {
                found = t;
            }
        }
        Assert.assertNotNull(found);
        Assert.assertEquals("TABLE", found.getType());
        Assert.assertEquals(3, found.getColumns().size());
        Assert.assertEquals("id", found.getColumns().get(0).getName());
        Assert.assertEquals("INTEGER", found.getColumns().get(0).getDbType());
        Assert.assertEquals("name", found.getColumns().get(1).getName());
    }

    @Test
    public void queryByParamsGuards() {
        QueryResult r = service.queryByParams(null, "SELECT 1", null, 0);
        Assert.assertEquals(Constants.ERROR_NO_DATA_SOURCE_FOUND, r.getError());
        r = service.queryByParams(ds, "", null, 0);
        Assert.assertEquals(Constants.ERROR_EMPTY_SQL_QUERY, r.getError());
        r = service.queryByParams(ds, null, null, 0);
        Assert.assertEquals(Constants.ERROR_EMPTY_SQL_QUERY, r.getError());
        Assert.assertEquals(Constants.EMPTY_JSON_ARRAY, r.getData());
    }

    @Test
    public void queryByParamsReturnsJsonRows() {
        QueryResult r = service.queryByParams(ds, "SELECT id, name, score FROM t ORDER BY id", null, 0);
        Assert.assertNull(r.getError());
        Assert.assertEquals(
                "[{\"id\":1,\"name\":\"a\",\"score\":1.5},{\"id\":2,\"name\":\"b\",\"score\":2.5},{\"id\":3,\"name\":\"c\",\"score\":3.5}]",
                r.getData());
        Assert.assertEquals(3, r.getColumns().size());
        Assert.assertEquals("id", r.getColumns().get(0).getName());
    }

    @Test
    public void queryByParamsRespectsResultLimit() {
        QueryResult r = service.queryByParams(ds, "SELECT id FROM t ORDER BY id", null, 2);
        Assert.assertEquals("[{\"id\":1},{\"id\":2}]", r.getData());

        props.setMaximumQueryRecords(1);
        r = service.queryByParams(ds, "SELECT id FROM t ORDER BY id", null, 2);
        Assert.assertEquals("[{\"id\":1}]", r.getData());

        props.setMaximumQueryRecords(Constants.MAXIMUM_QUERY_RECORDS_NOLIMIT);
        r = service.queryByParams(ds, "SELECT id FROM t ORDER BY id", null, 0);
        Assert.assertEquals("[{\"id\":1},{\"id\":2},{\"id\":3}]", r.getData());
    }

    @Test
    public void queryByParamsBindsSingleParam() {
        List<FilterParameter> params = Collections.singletonList(
                param(Constants.FILTER_TYPE_SINGLE, "n", "\"b\"", null));
        QueryResult r = service.queryByParams(ds, "SELECT id FROM t WHERE name = :n", params, 0);
        Assert.assertEquals("[{\"id\":2}]", r.getData());
    }

    @Test
    public void queryByParamsBindsSlicerList() {
        List<FilterParameter> params = Collections.singletonList(
                param(Constants.FILTER_TYPE_SLICER, "names", "[\"a\",\"c\"]", null));
        QueryResult r = service.queryByParams(ds, "SELECT id FROM t WHERE name IN (:names) ORDER BY id", params, 0);
        Assert.assertEquals("[{\"id\":1},{\"id\":3}]", r.getData());
    }

    @Test
    public void multipleStatementsOnlyRunLastByDefault() {
        QueryResult r = service.queryByParams(ds,
                "INSERT INTO t VALUES (9, 'z', 0.5); SELECT COUNT(*) AS c FROM t", null, 0);
        Assert.assertEquals("[{\"c\":3}]", r.getData());
    }

    @Test
    public void multipleStatementsRunAllWhenAllowed() {
        props.setAllowMultipleQueryStatements(true);
        QueryResult r = service.queryByParams(ds,
                "INSERT INTO t VALUES (9, 'z', 0.5); SELECT COUNT(*) AS c FROM t", null, 0);
        Assert.assertEquals("[{\"c\":4}]", r.getData());
    }

    @Test
    public void executeQueryJsonAndCsv() {
        QueryResult json = service.executeQuery(ds, "SELECT id, name FROM t ORDER BY id", Constants.CONTENT_TYPE_JSON);
        Assert.assertEquals("[{\"id\":1,\"name\":\"a\"},{\"id\":2,\"name\":\"b\"},{\"id\":3,\"name\":\"c\"}]", json.getData());

        QueryResult csv = service.executeQuery(ds, "SELECT id, name FROM t ORDER BY id", Constants.CONTENT_TYPE_CSV);
        Assert.assertEquals("id,name,\r\n1,a,\r\n2,b,\r\n3,c,\r\n", csv.getData());
    }

    @Test
    public void executeQueryHonoursMaximumRecords() {
        props.setMaximumQueryRecords(2);
        QueryResult csv = service.executeQuery(ds, "SELECT id FROM t ORDER BY id", Constants.CONTENT_TYPE_CSV);
        Assert.assertEquals("id,\r\n1,\r\n2,\r\n", csv.getData());
    }

    @Test
    public void getNamedParametersEmptyInputs() {
        Assert.assertTrue(service.getNamedParameters(null).isEmpty());
        Assert.assertTrue(service.getNamedParameters(Collections.emptyList()).isEmpty());
        // Incomplete parameters are skipped before the type is inspected.
        Assert.assertTrue(service.getNamedParameters(Arrays.asList(
                param("bogus", "x", "", null),
                param(null, "x", "v", null),
                param(Constants.FILTER_TYPE_SINGLE, null, "v", null))).isEmpty());
    }

    @Test
    public void getNamedParametersByType() throws Exception {
        Map<String, Object> m = service.getNamedParameters(Arrays.asList(
                param(Constants.FILTER_TYPE_USER_ATTRIBUTE, "ua", "raw", null),
                param(Constants.FILTER_TYPE_SINGLE, "s", "\"v\"", null),
                param(Constants.FILTER_TYPE_SLICER, "sl", "[\"x\",\"y\"]", null),
                param(Constants.FILTER_TYPE_SLICER, "empty", "[]", null),
                param(Constants.FILTER_TYPE_SLICER, "all", "[\"x\"]", "select all"),
                param(Constants.FILTER_TYPE_SLICER, "bad", "not json", null),
                param(Constants.FILTER_TYPE_SINGLE, "bad2", "{", null),
                param(Constants.FILTER_TYPE_DATE_PICKER, "d", "\"2020-01-02\"", null),
                param(Constants.FILTER_TYPE_DATE_PICKER, "d2", "\"\"", null),
                param(Constants.FILTER_TYPE_DATE_PICKER, "d3", "\"nope\"", null)));
        Assert.assertEquals("raw", m.get("ua"));
        Assert.assertEquals("v", m.get("s"));
        Assert.assertEquals(Arrays.asList("x", "y"), m.get("sl"));
        Assert.assertFalse(m.containsKey("empty"));
        Assert.assertFalse(m.containsKey("all"));
        Assert.assertFalse(m.containsKey("bad"));
        Assert.assertFalse(m.containsKey("bad2"));
        Assert.assertTrue(m.get("d") instanceof Date);
        Assert.assertEquals("2020-01-02", new SimpleDateFormat("yyyy-MM-dd").format((Date) m.get("d")));
        Assert.assertFalse(m.containsKey("d2"));
        Assert.assertFalse(m.containsKey("d3"));
        Assert.assertEquals(4, m.size());
    }

    @Test
    public void getNamedParametersUnknownTypeThrows() {
        try {
            service.getNamedParameters(Collections.singletonList(param("weird", "x", "v", null)));
            Assert.fail("expected exception");
        } catch (IllegalArgumentException e) {
            Assert.assertEquals("Unknown filter type", e.getMessage());
        }
    }
}

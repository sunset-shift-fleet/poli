package com.shzlw.poli.dao;

import com.shzlw.poli.dto.SharedReportRow;
import com.shzlw.poli.model.JdbcDataSource;
import com.shzlw.poli.model.Report;
import com.shzlw.poli.model.SharedReport;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations="classpath:application-test.properties")
@Sql(scripts = "classpath:schema-sqlite.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class ReportSharedDataSourceDaoCharacterizationTest {

    @Autowired
    ReportDao reportDao;

    @Autowired
    SharedReportDao sharedReportDao;

    @Autowired
    JdbcDataSourceDao jdbcDataSourceDao;

    @Autowired
    JdbcTemplate jt;

    @Test
    public void reportCrud() {
        Assert.assertNull(reportDao.findById(999));
        Assert.assertNull(reportDao.findByName("none"));
        Assert.assertTrue(reportDao.findAll().isEmpty());

        long id = reportDao.insert("r1", "{}", "proj");
        Report r = reportDao.findById(id);
        Assert.assertEquals("r1", r.getName());
        Assert.assertEquals("{}", r.getStyle());
        Assert.assertEquals("proj", r.getProject());
        Assert.assertEquals(id, reportDao.findByName("r1").getId());
        Assert.assertEquals(1, reportDao.findAll().size());

        r.setName("r2");
        r.setStyle("s");
        r.setProject("p2");
        Assert.assertEquals(1, reportDao.update(r));
        Report u = reportDao.findById(id);
        Assert.assertEquals("r2", u.getName());
        Assert.assertEquals("s", u.getStyle());
        Assert.assertEquals("p2", u.getProject());

        Assert.assertEquals(1, reportDao.delete(id));
        Assert.assertEquals(0, reportDao.delete(id));
        Assert.assertNull(reportDao.findById(id));
    }

    @Test
    public void reportViewerAndFavourites() {
        long rid = reportDao.insert("r1", "st", "pj");
        jt.update("INSERT INTO p_user(id, username, sys_role) VALUES(7, 'u', 'viewer')");
        jt.update("INSERT INTO p_group(id, name) VALUES(3, 'g')");
        jt.update("INSERT INTO p_group_user(group_id, user_id) VALUES(3, 7)");
        jt.update("INSERT INTO p_group_report(group_id, report_id) VALUES(3, ?)", rid);
        jt.update("INSERT INTO p_user_favourite(user_id, report_id) VALUES(7, ?)", rid);

        List<Report> viewer = reportDao.findByViewer(7);
        Assert.assertEquals(1, viewer.size());
        Assert.assertEquals("r1", viewer.get(0).getName());
        Assert.assertEquals("st", viewer.get(0).getStyle());
        Assert.assertTrue(reportDao.findByViewer(8).isEmpty());

        List<Report> favs = reportDao.findFavouritesByUserId(7);
        Assert.assertEquals(1, favs.size());
        Assert.assertEquals("r1", favs.get(0).getName());
        Assert.assertEquals("pj", favs.get(0).getProject());
        // style is not selected by the favourites query
        Assert.assertNull(favs.get(0).getStyle());
        Assert.assertTrue(reportDao.findFavouritesByUserId(8).isEmpty());
    }

    @Test
    public void sharedReportCrud() {
        Assert.assertNull(sharedReportDao.findById(1));
        Assert.assertNull(sharedReportDao.findByShareKey("k"));

        long id = sharedReportDao.insert("key1", 11, "report", 22, 1000L, 2000L);
        long id2 = sharedReportDao.insert("key2", 11, "dashboard", 23, 1001L, 2001L);
        Assert.assertTrue(id2 > id);

        SharedReport s = sharedReportDao.findById(id);
        Assert.assertEquals(id, s.getId());
        Assert.assertEquals("key1", s.getShareKey());
        Assert.assertEquals(11, s.getReportId());
        Assert.assertEquals("report", s.getReportType());
        Assert.assertEquals(22, s.getUserId());
        Assert.assertEquals(1000L, s.getCreatedAt());
        Assert.assertEquals(2000L, s.getExpiredBy());
        Assert.assertEquals(id2, sharedReportDao.findByShareKey("key2").getId());

        List<SharedReport> byReport = sharedReportDao.findByReportId(11);
        Assert.assertEquals(2, byReport.size());
        Assert.assertTrue(sharedReportDao.findByReportId(12).isEmpty());
        // findByReportId only maps share key and expiry
        Assert.assertEquals(0, byReport.get(0).getId());
        Assert.assertNull(byReport.get(0).getReportType());

        Assert.assertEquals(1, sharedReportDao.delete(id));
        Assert.assertEquals(0, sharedReportDao.delete(id));
        Assert.assertEquals(1, sharedReportDao.deleteByUserId(23));
        Assert.assertEquals(0, sharedReportDao.deleteByUserId(23));

        sharedReportDao.insert("key3", 30, "report", 1, 1L, 2L);
        Assert.assertEquals(1, sharedReportDao.deleteByReportId(30));
        Assert.assertEquals(0, sharedReportDao.deleteByReportId(30));
    }

    @Test
    public void sharedReportFindAllJoinsNames() {
        long rid = reportDao.insert("rep", "s", "p");
        jt.update("INSERT INTO p_user(id, username, sys_role) VALUES(5, 'creator', 'admin')");
        sharedReportDao.insert("k", rid, "report", 5, 1000L, 2000L);
        sharedReportDao.insert("orphan", 777, "report", 888, 1L, 2L);

        List<SharedReportRow> rows = sharedReportDao.findAll();
        Assert.assertEquals(2, rows.size());
        // ordered by created_at DESC
        SharedReportRow first = rows.get(0);
        Assert.assertEquals("k", first.getShareKey());
        Assert.assertEquals("rep", first.getReportName());
        Assert.assertEquals("creator", first.getCreatedBy());
        Assert.assertEquals("report", first.getReportType());
        Assert.assertNotNull(first.getCreateDateTime());
        Assert.assertNotNull(first.getExpirationDate());

        SharedReportRow second = rows.get(1);
        Assert.assertEquals("orphan", second.getShareKey());
        Assert.assertNull(second.getReportName());
        Assert.assertNull(second.getCreatedBy());
    }

    @Test
    public void jdbcDataSourceCrud() {
        Assert.assertNull(jdbcDataSourceDao.findById(1));
        Assert.assertNull(jdbcDataSourceDao.findByIdWithNoCredentials(1));
        Assert.assertTrue(jdbcDataSourceDao.findAllWithNoCredentials().isEmpty());

        JdbcDataSource ds = new JdbcDataSource();
        ds.setName("ds1");
        ds.setConnectionUrl("jdbc:sqlite::memory:");
        ds.setDriverClassName("org.sqlite.JDBC");
        ds.setUsername("user");
        ds.setPassword("secret");
        ds.setPing("select 1");
        long id = jdbcDataSourceDao.insert(ds);

        JdbcDataSource full = jdbcDataSourceDao.findById(id);
        Assert.assertEquals("ds1", full.getName());
        Assert.assertEquals("jdbc:sqlite::memory:", full.getConnectionUrl());
        Assert.assertEquals("org.sqlite.JDBC", full.getDriverClassName());
        Assert.assertEquals("user", full.getUsername());
        Assert.assertEquals("secret", full.getPassword());
        Assert.assertEquals("select 1", full.getPing());

        // password is stored encrypted, not in clear text
        String stored = jt.queryForObject("SELECT password FROM p_datasource WHERE id=?", String.class, id);
        Assert.assertNotEquals("secret", stored);

        JdbcDataSource info = jdbcDataSourceDao.findByIdWithNoCredentials(id);
        Assert.assertEquals("ds1", info.getName());
        Assert.assertEquals("user", info.getUsername());
        Assert.assertNull(info.getPassword());
        Assert.assertEquals(1, jdbcDataSourceDao.findAllWithNoCredentials().size());

        // update with empty password keeps the stored password
        full.setName("ds2");
        full.setPassword("");
        Assert.assertEquals(1, jdbcDataSourceDao.update(full));
        JdbcDataSource kept = jdbcDataSourceDao.findById(id);
        Assert.assertEquals("ds2", kept.getName());
        Assert.assertEquals("secret", kept.getPassword());

        // update with new password re-encrypts
        kept.setPassword("other");
        Assert.assertEquals(1, jdbcDataSourceDao.update(kept));
        Assert.assertEquals("other", jdbcDataSourceDao.findById(id).getPassword());

        Assert.assertEquals(1, jdbcDataSourceDao.delete(id));
        Assert.assertEquals(0, jdbcDataSourceDao.delete(id));
    }
}

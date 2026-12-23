package com.shzlw.poli.dao;

import com.shzlw.poli.model.CannedReport;
import com.shzlw.poli.model.Group;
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

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations="classpath:application-test.properties")
@Sql(scripts = "classpath:schema-sqlite.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class GroupCannedFavouriteDaoCharacterizationTest {

    @Autowired
    GroupDao groupDao;

    @Autowired
    CannedReportDao cannedReportDao;

    @Autowired
    UserFavouriteDao userFavouriteDao;

    @Test
    public void groupDao() {
        Assert.assertNull(groupDao.findById(999));
        Assert.assertTrue(groupDao.findAll().isEmpty());

        long id = groupDao.insertGroup("g1");
        Group g = groupDao.findById(id);
        Assert.assertEquals("g1", g.getName());
        Assert.assertEquals(1, groupDao.findAll().size());

        g.setName("g2");
        Assert.assertEquals(1, groupDao.updateGroup(g));
        Assert.assertEquals("g2", groupDao.findById(id).getName());

        Assert.assertTrue(groupDao.findGroupReports(id).isEmpty());
        groupDao.insertGroupReports(id, Arrays.asList(7L, 8L));
        Assert.assertEquals(2, groupDao.findGroupReports(id).size());
        groupDao.insertGroupReports(id, Collections.<Long>emptyList());
        Assert.assertEquals(2, groupDao.deleteGroupReports(id));
        Assert.assertEquals(0, groupDao.deleteGroupReports(id));
        Assert.assertEquals(0, groupDao.deleteGroupUsers(id));

        Assert.assertEquals(1, groupDao.deleteGroup(id));
        Assert.assertEquals(0, groupDao.deleteGroup(id));
        Assert.assertNull(groupDao.findById(id));
    }

    @Test
    public void cannedReportDao() {
        Assert.assertNull(cannedReportDao.findById(999));
        Assert.assertTrue(cannedReportDao.findAll().isEmpty());

        long id = cannedReportDao.insert(42, 1000L, "cr", "{\"a\":1}");
        CannedReport r = cannedReportDao.findById(id);
        Assert.assertEquals("cr", r.getName());
        Assert.assertEquals("{\"a\":1}", r.getData());
        Assert.assertEquals(1000L, r.getCreatedAt());
        // no matching user row: LEFT JOIN yields null created_by
        Assert.assertNull(r.getCreatedBy());

        Assert.assertEquals(1, cannedReportDao.findAll().size());
        Assert.assertNull(cannedReportDao.findAll().get(0).getData());
        Assert.assertEquals(1, cannedReportDao.findByUserId(42).size());
        Assert.assertEquals(0, cannedReportDao.findByUserId(43).size());

        Assert.assertEquals(1, cannedReportDao.delete(id));
        Assert.assertEquals(0, cannedReportDao.delete(id));

        cannedReportDao.insert(5, 1L, "a", null);
        cannedReportDao.insert(5, 2L, "b", null);
        Assert.assertEquals(2, cannedReportDao.deleteByUserId(5));
        Assert.assertEquals(0, cannedReportDao.deleteByUserId(5));
    }

    @Test
    public void userFavouriteDao() {
        Assert.assertFalse(userFavouriteDao.isFavourite(1, 2));
        Assert.assertEquals(1, userFavouriteDao.insertFavourite(1, 2));
        Assert.assertEquals(1, userFavouriteDao.insertFavourite(1, 3));
        Assert.assertEquals(1, userFavouriteDao.insertFavourite(4, 2));
        Assert.assertTrue(userFavouriteDao.isFavourite(1, 2));
        Assert.assertFalse(userFavouriteDao.isFavourite(2, 1));

        Assert.assertEquals(1, userFavouriteDao.deleteFavourite(1, 2));
        Assert.assertEquals(0, userFavouriteDao.deleteFavourite(1, 2));
        Assert.assertEquals(1, userFavouriteDao.deleteByUserId(1));
        Assert.assertEquals(1, userFavouriteDao.deleteByReportId(2));
        Assert.assertEquals(0, userFavouriteDao.deleteByReportId(2));
    }
}

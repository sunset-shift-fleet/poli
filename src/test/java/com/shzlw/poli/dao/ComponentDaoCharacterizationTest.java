package com.shzlw.poli.dao;

import com.shzlw.poli.model.Component;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations="classpath:application-test.properties")
@Sql(scripts = "classpath:schema-sqlite.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class ComponentDaoCharacterizationTest {

    @Autowired
    ComponentDao componentDao;

    private Component build(long reportId, String title) {
        Component c = new Component();
        c.setReportId(reportId);
        c.setJdbcDataSourceId(5);
        c.setTitle(title);
        c.setSqlQuery("select 1");
        c.setWidth(3);
        c.setHeight(4);
        c.setX(1);
        c.setY(2);
        c.setData("{}");
        c.setDrillThrough("dt");
        c.setStyle("st");
        c.setType("chart");
        c.setSubType("bar");
        return c;
    }

    @Test
    public void insertAndFind() {
        Assert.assertNull(componentDao.findById(999));
        Assert.assertTrue(componentDao.findByReportId(1).isEmpty());

        long id = componentDao.insert(build(1, "t1"));
        Component c = componentDao.findById(id);
        Assert.assertEquals(id, c.getId());
        Assert.assertEquals(1, c.getReportId());
        Assert.assertEquals(5, c.getJdbcDataSourceId());
        Assert.assertEquals("t1", c.getTitle());
        Assert.assertEquals("select 1", c.getSqlQuery());
        Assert.assertEquals(3, c.getWidth());
        Assert.assertEquals(4, c.getHeight());
        Assert.assertEquals(1, c.getX());
        Assert.assertEquals(2, c.getY());
        Assert.assertEquals("{}", c.getData());
        Assert.assertEquals("dt", c.getDrillThrough());
        Assert.assertEquals("st", c.getStyle());
        Assert.assertEquals("chart", c.getType());
        Assert.assertEquals("bar", c.getSubType());
        Assert.assertEquals(1, componentDao.findByReportId(1).size());
    }

    @Test
    public void updates() {
        long id = componentDao.insert(build(1, "t1"));
        Component c = componentDao.findById(id);

        c.setWidth(10);
        c.setHeight(11);
        c.setX(12);
        c.setY(13);
        Assert.assertEquals(1, componentDao.updatePosition(c));
        Component p = componentDao.findById(id);
        Assert.assertEquals(10, p.getWidth());
        Assert.assertEquals(11, p.getHeight());
        Assert.assertEquals(12, p.getX());
        Assert.assertEquals(13, p.getY());

        c.setStyle("new-style");
        c.setTitle("new-title");
        Assert.assertEquals(1, componentDao.updatePositionAndStyle(c));
        Component s = componentDao.findById(id);
        Assert.assertEquals("new-style", s.getStyle());
        Assert.assertEquals("new-title", s.getTitle());

        c.setSqlQuery("select 2");
        c.setData("[1]");
        c.setType("table");
        c.setSubType("x");
        c.setDrillThrough("d2");
        c.setJdbcDataSourceId(9);
        Assert.assertEquals(1, componentDao.updateData(c));
        Component d = componentDao.findById(id);
        Assert.assertEquals("select 2", d.getSqlQuery());
        Assert.assertEquals("[1]", d.getData());
        Assert.assertEquals("table", d.getType());
        Assert.assertEquals("x", d.getSubType());
        Assert.assertEquals("d2", d.getDrillThrough());
        Assert.assertEquals(9, d.getJdbcDataSourceId());

        Assert.assertEquals(1, componentDao.updateByDataSourceId(9));
        // NULL datasource_id is mapped to 0 by rs.getLong
        Assert.assertEquals(0, componentDao.findById(id).getJdbcDataSourceId());
        Assert.assertEquals(0, componentDao.updateByDataSourceId(9));
    }

    @Test
    public void deletes() {
        long a = componentDao.insert(build(1, "a"));
        long b = componentDao.insert(build(1, "b"));
        componentDao.insert(build(2, "c"));
        Assert.assertEquals(1, componentDao.delete(a));
        Assert.assertEquals(0, componentDao.delete(a));
        List<Component> left = componentDao.findByReportId(1);
        Assert.assertEquals(1, left.size());
        Assert.assertEquals(b, left.get(0).getId());

        Assert.assertEquals(1, componentDao.deleteByReportId(1));
        Assert.assertEquals(1, componentDao.deleteByDataSourceId(5));
        Assert.assertEquals(0, componentDao.deleteByDataSourceId(5));
    }

    @Test
    public void insertReportReturnsGeneratedId() {
        long first = componentDao.insert("r1", "s1");
        long second = componentDao.insert("r2", "s2");
        Assert.assertEquals(first + 1, second);
    }
}

package com.shzlw.poli.dao;

import com.shzlw.poli.model.SavedQuery;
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
public class SavedQueryDaoCharacterizationTest {

    @Autowired
    SavedQueryDao savedQueryDao;

    private SavedQuery make(String name, String endpoint) {
        SavedQuery q = new SavedQuery();
        q.setName(name);
        q.setSqlQuery("select 1");
        q.setJdbcDataSourceId(5);
        q.setEndpointName(endpoint);
        q.setEndpointAccessCode("code");
        return q;
    }

    @Test
    public void crud() {
        Assert.assertNull(savedQueryDao.find(12345));
        Assert.assertNull(savedQueryDao.findByEndpointName("nope"));

        long id = savedQueryDao.insert(make("alpha", "ep1"));
        long id2 = savedQueryDao.insert(make("beta", "ep2"));
        Assert.assertTrue(id2 > id);

        SavedQuery found = savedQueryDao.find(id);
        Assert.assertEquals("alpha", found.getName());
        Assert.assertEquals("select 1", found.getSqlQuery());
        Assert.assertEquals(5, found.getJdbcDataSourceId());
        Assert.assertEquals("ep1", found.getEndpointName());
        Assert.assertEquals("code", found.getEndpointAccessCode());

        List<SavedQuery> all = savedQueryDao.findAll();
        Assert.assertEquals(2, all.size());
        Assert.assertEquals(1, savedQueryDao.findAllByPage(1, 10, "alp").size());
        Assert.assertEquals(2, savedQueryDao.findAllByPage(1, 10, "").size());

        found.setName("gamma");
        found.setSqlQuery("select 2");
        Assert.assertEquals(1, savedQueryDao.update(found));
        Assert.assertEquals("gamma", savedQueryDao.find(id).getName());
        Assert.assertEquals("select 2", savedQueryDao.find(id).getSqlQuery());

        Assert.assertEquals(2, savedQueryDao.clearDataSourceId(5));
        Assert.assertEquals(0, savedQueryDao.find(id).getJdbcDataSourceId());

        Assert.assertEquals(1, savedQueryDao.delete(id));
        Assert.assertEquals(0, savedQueryDao.delete(id));
        Assert.assertEquals(1, savedQueryDao.findAll().size());
    }
}

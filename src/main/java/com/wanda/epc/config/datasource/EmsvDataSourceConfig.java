package com.wanda.epc.config.datasource;

import com.wanda.epc.config.MybatisSqlInterceptor;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

/**
 * @program: side-collect-service
 * @description: emsv数据库配置
 * @author: LianYanFei
 * @create: 2022-08-26 11:07
 **/
@Configuration
@EnableTransactionManagement
@MapperScan(basePackages = "com.wanda.epc.mapper.emsv", sqlSessionTemplateRef = "emsvSqlSessionTemplate")
public class EmsvDataSourceConfig {

    @Bean(name = "emsvDataSource")
    @ConfigurationProperties(prefix = "db.emsv")
    public DataSource emsvDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "emsvSqlSessionFactory")
    public SqlSessionFactory emsvSqlSessionFactory(@Qualifier("emsvDataSource") DataSource dataSource) throws Exception {
        SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
        sqlSessionFactoryBean.setDataSource(dataSource);
        sqlSessionFactoryBean.setTypeAliasesPackage("com.wanda.epc.entity.emsv");
        sqlSessionFactoryBean.setPlugins(new Interceptor[]{mybatisSqlInterceptor()});
        sqlSessionFactoryBean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/emsv/*.xml"));
        return sqlSessionFactoryBean.getObject();
    }

    @Bean(name = "emsvTransactionManager")
    public DataSourceTransactionManager emsvTransactionManager(@Qualifier("emsvDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean(name = "emsvSqlSessionTemplate")
    public SqlSessionTemplate emsvSqlSessionTemplate(@Qualifier("emsvSqlSessionFactory") SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    @Bean(name = "emsvSqlInterceptor")
    public MybatisSqlInterceptor mybatisSqlInterceptor() {
        MybatisSqlInterceptor mybatisSqlInterceptor = new MybatisSqlInterceptor();
        Properties properties = new Properties();
        mybatisSqlInterceptor.setProperties(properties);
        return mybatisSqlInterceptor;
    }
}

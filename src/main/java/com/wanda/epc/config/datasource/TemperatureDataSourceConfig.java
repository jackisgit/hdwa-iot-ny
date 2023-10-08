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
 * @description: temperature数据库配置
 * @author: LianYanFei
 * @create: 2022-08-26 11:07
 **/
@Configuration
@EnableTransactionManagement
@MapperScan(basePackages = "com.wanda.epc.mapper.temperature", sqlSessionTemplateRef = "temperatureSqlSessionTemplate")
public class TemperatureDataSourceConfig {

    @Bean(name = "temperatureDataSource")
    @ConfigurationProperties(prefix = "db.temperature")
    public DataSource temperatureDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "temperatureSqlSessionFactory")
    public SqlSessionFactory temperatureSqlSessionFactory(@Qualifier("temperatureDataSource") DataSource dataSource) throws Exception {
        SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
        sqlSessionFactoryBean.setDataSource(dataSource);
        sqlSessionFactoryBean.setTypeAliasesPackage("com.wanda.epc.entity.temperature");
        sqlSessionFactoryBean.setPlugins(new Interceptor[]{mybatisSqlInterceptor()});
        sqlSessionFactoryBean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/temperature/*.xml"));
        return sqlSessionFactoryBean.getObject();
    }

    @Bean(name = "temperatureTransactionManager")
    public DataSourceTransactionManager temperatureTransactionManager(@Qualifier("temperatureDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean(name = "temperatureSqlSessionTemplate")
    public SqlSessionTemplate temperatureSqlSessionTemplate(@Qualifier("temperatureSqlSessionFactory") SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    @Bean(name = "temperatureSqlInterceptor")
    public MybatisSqlInterceptor mybatisSqlInterceptor() {
        MybatisSqlInterceptor mybatisSqlInterceptor = new MybatisSqlInterceptor();
        Properties properties = new Properties();
        mybatisSqlInterceptor.setProperties(properties);
        return mybatisSqlInterceptor;
    }
}

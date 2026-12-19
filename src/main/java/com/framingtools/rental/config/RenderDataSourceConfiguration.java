package com.framingtools.rental.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.net.URI;
import java.util.Locale;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class RenderDataSourceConfiguration {
 @Bean
 @ConditionalOnProperty(name="DATABASE_URL")
 public HikariDataSource renderDataSource(Environment environment){
  URI connection=URI.create(environment.getRequiredProperty("DATABASE_URL"));
  String scheme=connection.getScheme();
  if(scheme==null||!scheme.toLowerCase(Locale.ROOT).startsWith("postgres")||
     connection.getHost()==null||connection.getRawPath()==null||connection.getPort()<1){
   throw new IllegalStateException("DATABASE_URL must be a PostgreSQL connection URL.");
  }
  HikariConfig config=new HikariConfig();
  config.setJdbcUrl("jdbc:postgresql://"+connection.getHost()+":"+connection.getPort()+connection.getRawPath());
  config.setUsername(environment.getRequiredProperty("DATABASE_USERNAME"));
  config.setPassword(environment.getRequiredProperty("DATABASE_PASSWORD"));
  config.setDriverClassName("org.postgresql.Driver");
  return new HikariDataSource(config);
 }
}

package ar.edu.utn.frba.ddsi.logistica.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import dev.morphia.Datastore;
import dev.morphia.Morphia;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MorphiaConfig {
  @Bean
  public MongoClient mongoClient(MongoProperties properties) {
    return MongoClients.create(properties.getUri());
  }

  @Bean
  public Datastore datastore(MongoClient mongoClient, MongoProperties properties) {
    Datastore datastore = Morphia.createDatastore(mongoClient, properties.getDatabase());
    //datastore.getMapper().mapPackage("ar.edu.utn.frba.ddsi.logistica.models.entities");
    //datastore.ensureIndexes();
    return datastore;
  }
}

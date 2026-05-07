package edu.mongoTaskManager.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class MongoConfig {
    @Bean
    @Primary
    public MongoClient mongoClient(){
//        return MongoClients.create("mongodb://admin:123456@localhost:21017/new_sstu_database?authSource=admin");
        return MongoClients.create("mongodb://admin:123456@localhost:27017/"); //tp480s
//        return MongoClients.create("mongodb://localhost:27017/"); //sstu 411 //pc2
    }

    @Bean
    @Qualifier("tasks")
    public MongoCollection<Document> tasksCollection(MongoClient mongoClient){
        return mongoClient.getDatabase("new_sstu_database").getCollection("tasks");
    }
}

package spotify.music.match.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@Configuration
@EnableMongoAuditing  //allows mongo to automatically handle createdat and updatedat annotations timestamps
public class MongoConfig {
}


/*
Without Auditing
Service
   ↓
setCreatedAt()
setUpdatedAt()

With Auditing
Service
   ↓
save()
   ↓
Spring automatically fills timestamps
 */
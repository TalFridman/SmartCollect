package smartcollect.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.map.repository.config.EnableMapRepositories;

@Configuration
@EnableMapRepositories(basePackages = "smartcollect.repositories")
public class KeyValueStoreConfig {
}
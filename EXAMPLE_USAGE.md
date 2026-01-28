# Example Spring Boot Application Using agent-builder4j

This example shows how to use the agent-builder4j library in your Spring Boot application.

## Project Setup

### 1. Create a new Spring Boot application

```xml
<!-- pom.xml -->
<project>
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.4.1</version>
    </parent>
    
    <groupId>com.example</groupId>
    <artifactId>my-ai-app</artifactId>
    <version>1.0.0</version>
    
    <properties>
        <java.version>21</java.version>
    </properties>
    
    <dependencies>
        <!-- Spring Boot Web Starter -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        
        <!-- Agent Builder 4J Library -->
        <dependency>
            <groupId>com.kssasarma</groupId>
            <artifactId>agent-builder4j</artifactId>
            <version>0.0.1-SNAPSHOT</version>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

### 2. Configure your application

```yaml
# application.yml
spring:
  application:
    name: my-ai-app

agent-builder:
  openai-api-key: ${OPENAI_API_KEY}  # Will use env variable
  enabled: true
```

Or use `application.properties`:
```properties
spring.application.name=my-ai-app
agent-builder.openai-api-key=${OPENAI_API_KEY}
agent-builder.enabled=true
```

### 3. Create your main application class

```java
package com.example.myaiapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MyAiApplication {
    public static void main(String[] args) {
        SpringApplication.run(MyAiApplication.class, args);
    }
}
```

### 4. Use the SQLAgent (from library)

```java
package com.example.myaiapp.controller;

import com.kssasarma.examples.SQLAgent;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sql")
public class SqlController {

    private final SQLAgent sqlAgent;

    public SqlController(SQLAgent sqlAgent) {
        this.sqlAgent = sqlAgent;
    }

    @PostMapping("/generate")
    public String generateSql(@RequestBody String userRequest) {
        sqlAgent.call(userRequest);
        return "SQL generation completed";
    }
}
```

### 5. Create your own custom agent

```java
package com.example.myaiapp.agent;

import com.kssasarma.models.AbstractAgent;
import com.kssasarma.models.AgentMetadata;
import com.kssasarma.models.AgentPrompts;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class WeatherAgent extends AbstractAgent {

    @Autowired
    public WeatherAgent(ChatClient chatClient) {
        super(chatClient);
    }

    @Override
    public AgentMetadata getMetadata() {
        return new AgentMetadata(
            "WeatherAgent",
            "Provides weather information and forecasts"
        );
    }

    @Override
    public AgentPrompts getPrompts() {
        return new AgentPrompts(
            "You are a weather assistant. Provide accurate weather information.",
            "Help the user with their weather-related query."
        );
    }

    @Override
    public List<ToolCallback> getTools() {
        ToolCallback getWeather = FunctionToolCallback
            .builder("get_weather", this::getWeather)
            .description("Gets current weather for a city")
            .inputType(WeatherRequest.class)
            .build();
            
        return List.of(getWeather);
    }

    public String getWeather(WeatherRequest request) {
        // In real app, call a weather API
        return String.format("Weather in %s: Sunny, 25°C", request.city());
    }

    public record WeatherRequest(String city, String unit) {}
}
```

### 6. Use your custom agent

```java
package com.example.myaiapp.controller;

import com.example.myaiapp.agent.WeatherAgent;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherAgent weatherAgent;

    public WeatherController(WeatherAgent weatherAgent) {
        this.weatherAgent = weatherAgent;
    }

    @GetMapping
    public String getWeather(@RequestParam String query) {
        weatherAgent.call(query);
        return "Weather query processed";
    }
}
```

### 7. Direct ChatClient usage

```java
package com.example.myaiapp.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String chat(String message) {
        return chatClient.prompt()
            .user(message)
            .call()
            .content();
    }

    public String chatWithContext(String message, String context) {
        return chatClient.prompt()
            .system("Context: " + context)
            .user(message)
            .call()
            .content();
    }
}
```

## Running the Application

1. **Set your OpenAI API Key**:
   ```bash
   export OPENAI_API_KEY=sk-your-api-key-here
   ```

2. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

3. **Test the endpoints**:
   ```bash
   # Test SQL generation
   curl -X POST http://localhost:8080/api/sql/generate \
     -H "Content-Type: text/plain" \
     -d "Find all users who registered in the last 30 days"

   # Test weather agent
   curl http://localhost:8080/api/weather?query="What's the weather in New York?"
   ```

## What You Get Automatically

When you include the agent-builder4j library, you automatically get:

✅ `OpenAiApi` bean - Pre-configured OpenAI client  
✅ `OpenAiChatModel` bean - Chat model ready to use  
✅ `ChatClient` bean - Spring AI Chat Client  
✅ `SQLAgent` bean - Example SQL agent  
✅ All your custom agents (annotated with `@Component`)  

## Customizing the Configuration

### Override ChatClient

```java
@Configuration
public class CustomConfig {

    @Bean
    public ChatClient customChatClient(OpenAiChatModel chatModel) {
        return ChatClient.builder(chatModel)
            .defaultSystem("You are a helpful assistant for XYZ company")
            .defaultAdvisors()
            .build();
    }
}
```

### Disable Auto-Configuration

```properties
agent-builder.enabled=false
```

Then manually configure what you need.

## Best Practices

1. **Environment Variables**: Store API keys in environment variables, not in code
2. **Component Scanning**: Ensure Spring can find your agents by proper package structure
3. **Error Handling**: Add proper error handling around agent calls
4. **Async Processing**: Consider using `@Async` for long-running agent operations
5. **Logging**: Add logging to track agent interactions

## Complete Example Structure

```
my-ai-app/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── example/
│       │           └── myaiapp/
│       │               ├── MyAiApplication.java
│       │               ├── agent/
│       │               │   └── WeatherAgent.java
│       │               ├── controller/
│       │               │   ├── SqlController.java
│       │               │   └── WeatherController.java
│       │               └── service/
│       │                   └── ChatService.java
│       └── resources/
│           └── application.yml
└── pom.xml
```

This structure keeps your code organized and makes it easy to add more agents and services as needed.

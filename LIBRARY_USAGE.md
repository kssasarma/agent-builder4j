# Agent Builder 4J - Spring Boot Starter Library

A Spring Boot starter library for building AI agents with Spring AI and OpenAI.

## Installation

Add this dependency to your Spring Boot application's `pom.xml`:

```xml
<dependency>
    <groupId>com.kssasarma</groupId>
    <artifactId>agent-builder4j</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

## Configuration

### Option 1: Using application.properties/yml

```properties
# OpenAI API Key
agent-builder.openai-api-key=sk-your-api-key-here

# Optional: Disable auto-configuration if needed
# agent-builder.enabled=false
```

Or in `application.yml`:

```yaml
agent-builder:
  openai-api-key: sk-your-api-key-here
  enabled: true  # default is true
```

### Option 2: Using Environment Variable

```bash
export OPENAI_API_KEY=sk-your-api-key-here
```

The library will automatically:
1. Check `agent-builder.openai-api-key` property first
2. Fall back to `OPENAI_API_KEY` environment variable

## Usage

### 1. Auto-Configuration (Recommended)

The library auto-configures the following beans:
- `OpenAiApi` - OpenAI API client
- `OpenAiChatModel` - Chat model
- `ChatClient` - Spring AI Chat Client
- `SQLAgent` - Example SQL agent (auto-discovered via component scan)

Simply inject and use:

```java
import com.kssasarma.examples.SQLAgent;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MyApplication {

    public static void main(String[] args) {
        SpringApplication.run(MyApplication.class, args);
    }

    @Bean
    CommandLineRunner demo(SQLAgent sqlAgent) {
        return args -> {
            sqlAgent.call("Generate a SQL query to find all users");
        };
    }
}
```

### 2. Create Custom Agents

Create your own agents by extending `AbstractAgent`:

```java
package com.yourcompany.agents;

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
public class CustomerServiceAgent extends AbstractAgent {

    @Autowired
    public CustomerServiceAgent(ChatClient chatClient) {
        super(chatClient);
    }

    @Override
    public AgentMetadata getMetadata() {
        return new AgentMetadata(
            "CustomerServiceAgent",
            "An AI agent for handling customer service inquiries"
        );
    }

    @Override
    public AgentPrompts getPrompts() {
        return new AgentPrompts(
            "You are a helpful customer service agent. Always be polite and professional.",
            "Please help the customer with their inquiry."
        );
    }

    @Override
    public List<ToolCallback> getTools() {
        ToolCallback lookupOrder = FunctionToolCallback
            .builder("lookup_order", this::lookupOrder)
            .description("Looks up an order by order ID")
            .inputType(String.class)
            .build();
            
        return List.of(lookupOrder);
    }

    public String lookupOrder(String orderId) {
        // Your order lookup logic
        return "Order details for: " + orderId;
    }
}
```

### 3. Use in REST Controllers

```java
import com.kssasarma.examples.SQLAgent;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final SQLAgent sqlAgent;

    public AgentController(SQLAgent sqlAgent) {
        this.sqlAgent = sqlAgent;
    }

    @PostMapping("/query")
    public String generateQuery(@RequestBody String userRequest) {
        sqlAgent.call(userRequest);
        return "Query generated";
    }
}
```

### 4. Inject ChatClient Directly

If you want to use the ChatClient directly without agents:

```java
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class MyService {

    private final ChatClient chatClient;

    public MyService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String askQuestion(String question) {
        return chatClient.prompt()
            .user(question)
            .call()
            .content();
    }
}
```

## Auto-Configuration Details

### Beans Provided

| Bean Type | Condition | Description |
|-----------|-----------|-------------|
| `OpenAiApi` | `@ConditionalOnMissingBean` | OpenAI API client |
| `OpenAiChatModel` | `@ConditionalOnMissingBean` | Chat model for OpenAI |
| `ChatClient` | `@ConditionalOnMissingBean` | Spring AI Chat Client |
| All `@Component` agents | Component scan | Auto-discovered from `com.kssasarma` |

### Conditional Configuration

The auto-configuration will activate when:
- `OpenAiApi` and `ChatClient` classes are on the classpath
- `agent-builder.enabled` property is not set to `false`

To disable auto-configuration:
```properties
agent-builder.enabled=false
```

### Custom Configuration

You can override any bean by defining your own:

```java
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CustomAgentConfig {

    @Bean
    public ChatClient customChatClient(OpenAiChatModel chatModel) {
        return ChatClient.builder(chatModel)
            .defaultSystem("Custom system prompt")
            .build();
    }
}
```

## Component Scanning

The library scans the `com.kssasarma` package for components. If you want to use agents from this library in your application, make sure your Spring Boot application can see them:

```java
@SpringBootApplication
@ComponentScan(basePackages = {"com.yourcompany", "com.kssasarma"})
public class MyApplication {
    // ...
}
```

Or simply let Spring Boot's default scanning work if your main class is in a parent package.

## Configuration Properties Reference

| Property | Type | Default | Description |
|----------|------|---------|-------------|
| `agent-builder.enabled` | boolean | `true` | Enable/disable auto-configuration |
| `agent-builder.openai-api-key` | String | - | OpenAI API key (falls back to `OPENAI_API_KEY` env var) |

## Examples

### Example 1: Simple CLI Application

```java
@SpringBootApplication
public class CliApp implements CommandLineRunner {

    @Autowired
    private SQLAgent sqlAgent;

    public static void main(String[] args) {
        SpringApplication.run(CliApp.class, args);
    }

    @Override
    public void run(String... args) {
        sqlAgent.call("Create a query to find top 10 customers");
    }
}
```

### Example 2: REST API

```java
@RestController
@RequestMapping("/ai")
public class AiController {

    private final ChatClient chatClient;

    public AiController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody Map<String, String> request) {
        String response = chatClient.prompt()
            .user(request.get("message"))
            .call()
            .content();
            
        return Map.of("response", response);
    }
}
```

### Example 3: Scheduled Tasks

```java
@Component
public class ScheduledAgentTask {

    private final SQLAgent sqlAgent;

    public ScheduledAgentTask(SQLAgent sqlAgent) {
        this.sqlAgent = sqlAgent;
    }

    @Scheduled(cron = "0 0 * * * *")  // Every hour
    public void generateReportQuery() {
        sqlAgent.call("Generate a query for hourly sales report");
    }
}
```

## Building the Library

To build and install the library locally:

```bash
mvn clean install
```

To use in other projects, add the dependency as shown in the Installation section.

## Requirements

- Java 21+
- Spring Boot 3.4.1+
- OpenAI API Key

## License

[Your License Here]

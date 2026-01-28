# Agent Builder Framework

A Spring Boot starter library for building AI agents using Spring AI 2.0.0-M1 and OpenAI. This library provides a clean, extensible architecture following SOLID principles with Spring Boot auto-configuration support.

## Features

- **Spring Boot Auto-Configuration**: Zero-config setup in Spring Boot applications
- **SOLID Principles**: Clean architecture with proper separation of concerns
- **Design Patterns**: Template Method, Builder, Strategy patterns
- **Spring AI Integration**: Native support for Spring AI tools and function calling
- **Extensible**: Create custom agents by extending AbstractAgent
- **Tool Registry**: Support for LLM tool/function calling capabilities
- **OpenAI Integration**: Ready-to-use OpenAI ChatModel integration
- **Configuration Properties**: Externalized configuration support

## Quick Start (For Library Users)

### 1. Add Dependency

Add to your Spring Boot application's `pom.xml`:

```xml
<dependency>
    <groupId>com.kssasarma</groupId>
    <artifactId>agent-builder4j</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

### 2. Configure

In your `application.properties`:
```properties
agent-builder.openai-api-key=sk-your-api-key-here
```

Or use environment variable:
```bash
export OPENAI_API_KEY=sk-your-api-key-here
```

### 3. Use in Your Spring Boot App

```java
@SpringBootApplication
public class MyApp {
    public static void main(String[] args) {
        SpringApplication.run(MyApp.class, args);
    }

    @Bean
    CommandLineRunner demo(SQLAgent sqlAgent, ChatClient chatClient) {
        return args -> {
            // Use the auto-configured SQLAgent
            sqlAgent.call("Generate a SQL query to find all users");
            
            // Or use ChatClient directly
            String response = chatClient.prompt()
                .user("Hello!")
                .call()
                .content();
        };
    }
}
```

## Documentation

- **[Library Usage Guide](LIBRARY_USAGE.md)** - Complete guide for using this library in your Spring Boot app
- **[Example Application](EXAMPLE_USAGE.md)** - Full example Spring Boot application
- **[Spring DI Setup](SPRING_DI_SETUP.md)** - Technical details about the Spring configuration

## For Library Developers

### Building the Library

```bash
mvn clean install
```

This installs the library to your local Maven repository.

```java
public class SQLAgent extends AbstractAgent {
    
    public SQLAgent(ChatClient.Builder builder) {
        super(builder);
    }

    @Override
    public AgentMetadata getMetadata() {
        return new AgentMetadata("SQLAgent", 
            "An agent that can generate and execute SQL queries based on user input.");
    }

    @Override
    public AgentPrompts getPrompts() {
        return new AgentPrompts(
            "You are SQLAgent, an AI agent that generates and executes SQL queries...",
            "Generate and execute SQL queries based on the user's requests...");
    }

    @Override
    public List<ToolCallback> getTools() {
        ToolCallback executeSqlTool = FunctionToolCallback
            .builder("execute_sql_query", this::executeSql)
            .description("Executes a read-only SQL SELECT query and returns the result")
            .inputType(String.class)
            .build();
        
        return List.of(executeSqlTool);
    }

    public void executeSql(String sqlQuery) {
        System.out.println("Executing SQL Query: " + sqlQuery);
        // Your SQL execution logic here
    }
}
```

## Architecture

### Core Components

1. **Agent Interface**: Defines the contract for all agents
   - `getMetadata()`: Returns agent name and description
   - `getPrompts()`: Returns system and user prompts
   - `getTools()`: Returns list of tools available to the LLM

2. **AbstractAgent**: Abstract base class implementing Agent interface
   - Manages ChatClient instance
   - Implements `call()` method that orchestrates LLM interaction with tools

3. **SQLAgent**: Example concrete implementation showing tool calling

4. **Main**: Entry point demonstrating proper OpenAI setup

### Design Patterns

- **Template Method**: AbstractAgent provides the call() implementation
- **Builder**: OpenAiApi and ChatClient use builder pattern
- **Dependency Inversion**: Agents depend on ChatClient.Builder abstraction

## Creating Custom Agents

To create your own agent:

1. **Extend AbstractAgent**:

```java
public class MyCustomAgent extends AbstractAgent {
    
    public MyCustomAgent(ChatClient.Builder builder) {
        super(builder);
    }
    
    @Override
    public AgentMetadata getMetadata() {
        return new AgentMetadata(
            "MyCustomAgent", 
            "Description of what your agent does"
        );
    }
    
    @Override
    public AgentPrompts getPrompts() {
        return new AgentPrompts(
            "System prompt: You are a helpful AI assistant that...",
            "User prompt: Help me with..."
        );
    }
    
    @Override
    public List<ToolCallback> getTools() {
        ToolCallback myTool = FunctionToolCallback
            .builder("my_tool_name", this::myToolMethod)
            .description("What this tool does")
            .inputType(String.class)
            .build();
        
        return List.of(myTool);
    }
    
    public String myToolMethod(String input) {
        // Your tool implementation
        return "Tool result: " + input;
    }
}
```

2. **Use your agent in Main**:

```java
public static void main(String[] args) {
    String apiKey = System.getenv("OPENAI_API_KEY");
    OpenAiApi openAiApi = OpenAiApi.builder().apiKey(apiKey).build();
    OpenAiChatModel chatModel = OpenAiChatModel.builder().openAiApi(openAiApi).build();
    ChatClient.Builder builder = ChatClient.builder(chatModel);
    
    AbstractAgent myAgent = new MyCustomAgent(builder);
    myAgent.call();
}
```

## Creating Custom Tools

Tools are defined as ToolCallback instances using FunctionToolCallback:

```java
// Define a tool that takes a String input and returns a String
public String calculateSum(String numbers) {
    // Parse and calculate
    return "Result: " + sum;
}

// Register in getTools()
ToolCallback calcTool = FunctionToolCallback
    .builder("calculate_sum", this::calculateSum)
    .description("Calculates the sum of comma-separated numbers")
    .inputType(String.class)
    .build();
```

For complex inputs, create a record class:

```java
public record WeatherRequest(String city, String unit) {}

public String getWeather(WeatherRequest request) {
    return "Weather in " + request.city() + ": Sunny";
}

ToolCallback weatherTool = FunctionToolCallback
    .builder("get_weather", this::getWeather)
    .description("Gets current weather for a city")
    .inputType(WeatherRequest.class)
    .build();
```

## Configuration

### Environment Variables

Set your OpenAI API key:

**Windows (PowerShell):**
```powershell
$env:OPENAI_API_KEY="sk-your-api-key-here"
```

**Linux/Mac:**
```bash
export OPENAI_API_KEY=sk-your-api-key-here
```

### Customizing the LLM Model

Modify Main.java to specify different models or options:

```java
OpenAiChatOptions options = OpenAiChatOptions.builder()
    .model("gpt-4")
    .temperature(0.7)
    .maxTokens(2000)
    .build();

OpenAiChatModel chatModel = OpenAiChatModel.builder()
    .openAiApi(openAiApi)
    .defaultOptions(options)
    .build();
```

## Dependencies

- Spring AI 2.0.0-M1
  - spring-ai-client-chat
  - spring-ai-starter-model-chat-memory
  - spring-ai-openai
- Lombok 1.18.42
- Java 21

## Project Structure

```
agent-builder4j/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/kssasarma/
│       │       ├── Main.java              # Entry point with OpenAI setup
│       │       ├── examples/
│       │       │   └── SQLAgent.java      # Example agent with tool calling
│       │       └── models/
│       │           ├── Agent.java         # Agent interface
│       │           ├── AbstractAgent.java # Base implementation
│       │           ├── AgentMetadata.java # Agent metadata model
│       │           └── AgentPrompts.java  # Agent prompts model
│       └── resources/
│           ├── logback.xml
│           └── logback-spring.xml
├── pom.xml
└── README.md
```

## How Tool Calling Works

1. **Agent defines available tools** via `getTools()` method
2. **AbstractAgent.call()** sends prompts + tool definitions to OpenAI
3. **OpenAI decides** whether to call any tools based on the user query
4. **Spring AI automatically executes** the tool functions when OpenAI requests them
5. **Results are sent back** to OpenAI for final response generation
6. **Final response** is returned to the user

## Troubleshooting

### "OPENAI_API_KEY environment variable is not set"
Set the environment variable before running the application.

### Build failures
Ensure you have Java 21 and Maven 3.6+ installed:
```bash
java -version
mvn -version
```

### API errors
Verify your OpenAI API key is valid and has sufficient credits.

## License

This project is for demonstration purposes. Feel free to use and modify as needed.

## Contributing

Contributions are welcome! Please ensure all tests pass before submitting pull requests.

## Additional Resources

- [Spring AI Documentation](https://docs.spring.io/spring-ai/reference/)
- [OpenAI API Documentation](https://platform.openai.com/docs/)
- [Spring AI Tool Calling Guide](https://docs.spring.io/spring-ai/reference/api/tools.html)
3. Service layer usage
4. Async execution
5. Parallel execution

## Project Structure

```
agent-builder4j/
├── src/
│   ├── main/
│   │   ├── java/com/kssasarma/
│   │   │   ├── agents/          # Agent implementations
│   │   │   │   └── BossAgent.java
│   │   │   ├── models/          # Core models
│   │   │   │   ├── Agent.java
│   │   │   │   ├── BaseAgent.java
│   │   │   │   ├── AgentResult.java
│   │   │   │   └── AgentConfig.java
│   │   │   ├── services/        # Service layer
│   │   │   │   ├── AgentExecutor.java
│   │   │   │   └── ToolRegistry.java
│   │   │   ├── tools/           # Tool implementations
│   │   │   │   ├── ExampleTools.java
│   │   │   │   ├── CalculatorRequest.java
│   │   │   │   └── WeatherRequest.java
│   │   │   └── AgentDemo.java   # Demo/examples
│   │   └── resources/
│   │       └── logback-spring.xml
│   └── test/
├── pom.xml
└── README.md
```

## License

MIT License

## Contributing

Contributions welcome! Please follow the existing patterns and SOLID principles.

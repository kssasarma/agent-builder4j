# Spring Dependency Injection Setup (Without Spring Boot)

## Overview

The project now uses Spring Framework's dependency injection (without Spring Boot) to automatically wire beans. This eliminates the need for manual bean creation in Main.java.

## What Changed

### 1. Added Dependencies ([pom.xml](pom.xml))
```xml
<!-- Spring Context for DI -->
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-context</artifactId>
    <version>6.2.1</version>
</dependency>

<!-- Spring Retry - Required by Spring AI -->
<dependency>
    <groupId>org.springframework.retry</groupId>
    <artifactId>spring-retry</artifactId>
    <version>2.0.12</version>
</dependency>
```

### 2. Created Spring Configuration Class ([AppConfig.java](src/main/java/com/kssasarma/config/AppConfig.java))
```java
@Configuration
@ComponentScan(basePackages = "com.kssasarma")
public class AppConfig {
    @Bean
    public OpenAiApi openAiApi() {
        // Creates OpenAI API client
    }
    
    @Bean
    public OpenAiChatModel openAiChatModel(OpenAiApi openAiApi) {
        // Creates chat model
    }
    
    @Bean
    public ChatClient chatClient(OpenAiChatModel chatModel) {
        // Creates ChatClient
    }
}
```

### 3. Updated AbstractAgent
- Changed constructor to accept `ChatClient` directly (not Builder)
- Added `@Autowired` for constructor injection

### 4. Updated SQLAgent
- Added `@Component` annotation for component scanning
- Updated constructor to accept `ChatClient`
- Spring automatically injects the bean

### 5. Simplified Main.java
**Before:**
```java
// Manual bean creation
OpenAiApi openAiApi = OpenAiApi.builder().apiKey(apiKey).build();
OpenAiChatModel chatModel = OpenAiChatModel.builder().openAiApi(openAiApi).build();
ChatClient.Builder builder = ChatClient.builder(chatModel);
AbstractAgent sqlAgent = new SQLAgent(builder);
```

**After:**
```java
// Spring handles all bean creation and wiring
try (AnnotationConfigApplicationContext context = 
        new AnnotationConfigApplicationContext(AppConfig.class)) {
    SQLAgent sqlAgent = context.getBean(SQLAgent.class);
    sqlAgent.call("Your query here");
}
```

## How It Works

1. **Startup**: `AnnotationConfigApplicationContext` loads `AppConfig`
2. **Component Scan**: Finds all `@Component` classes (like SQLAgent)
3. **Bean Creation**: Spring creates beans in order:
   - `OpenAiApi` (requires OPENAI_API_KEY env var)
   - `OpenAiChatModel` (injected with OpenAiApi)
   - `ChatClient` (injected with OpenAiChatModel)
   - `SQLAgent` (injected with ChatClient)
4. **Dependency Injection**: Spring wires all dependencies automatically

## Benefits

✅ **No Manual Wiring**: Spring handles all bean creation
✅ **Testability**: Easy to mock dependencies for testing  
✅ **Separation of Concerns**: Configuration separate from business logic
✅ **Type Safety**: Constructor injection ensures required dependencies
✅ **Singleton Management**: Spring manages bean lifecycle

## Running the Application

```powershell
# Set API key
$env:OPENAI_API_KEY="your-api-key"

# Run
mvn exec:java "-Dexec.mainClass=com.kssasarma.Main"
```

## Creating New Agents

Just add `@Component` and Spring will handle the rest:

```java
@Component
public class MyNewAgent extends AbstractAgent {
    @Autowired
    public MyNewAgent(ChatClient chatClient) {
        super(chatClient);
    }
    
    // Implement abstract methods...
}
```

Then use it:
```java
MyNewAgent agent = context.getBean(MyNewAgent.class);
agent.call("Your prompt");
```

## Configuration Notes

- **API Key**: Still required via `OPENAI_API_KEY` environment variable
- **Bean Scope**: All beans are singletons by default
- **Component Scan**: Scans `com.kssasarma` package and sub-packages
- **No Spring Boot**: Pure Spring Framework - lightweight and explicit

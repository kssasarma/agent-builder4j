package com.kssasarma.models;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;

public abstract class AbstractAgent implements Agent {

	protected final ChatClient chatClient;
	private final List<ToolCallback> cachedTools;

	protected AbstractAgent(ChatClient chatClient) {
		this.chatClient = chatClient;
		// Cache tools once during construction to prevent recreating callbacks
		this.cachedTools = getTools();
	}

	@Override
	public String perform(String input) {

		String response = chatClient
				.prompt()
				.system(getPrompts().getSystemPrompt())
				.user(input)
				.toolCallbacks(cachedTools)
				.call()
				.content();

		System.out.println("Agent Response: " + response);
		return "Query executed.";
	}
}

package com.kssasarma.models;

import java.util.List;

import org.springframework.ai.tool.ToolCallback;

public interface Agent {
	AgentMetadata getMetadata();

	AgentPrompts getPrompts();
	
	List<ToolCallback> getTools();	
	
	String perform(String input);
}

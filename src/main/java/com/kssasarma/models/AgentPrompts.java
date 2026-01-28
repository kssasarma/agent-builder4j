package com.kssasarma.models;

public class AgentPrompts {

	private String systemPrompt;
	private String userPrompt;

	public AgentPrompts(String systemPrompt, String userPrompt) {
		this.systemPrompt = systemPrompt;
		this.userPrompt = userPrompt;
	}

	public String getSystemPrompt() {
		return systemPrompt;
	}

	public String getUserPrompt() {
		return userPrompt;
	}
}

package com.kssasarma.models;

public class BaseAgent implements Agent {
	@Override
	public AgentResult perform(String task) {
		return new AgentResult();
	}

}

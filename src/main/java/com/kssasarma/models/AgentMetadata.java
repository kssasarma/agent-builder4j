package com.kssasarma.models;

import java.util.Objects;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AgentMetadata {

	private String name;
	private String description;

	public AgentMetadata(String name, String description) {
		this.name = Objects.requireNonNull(name);
		this.description = Objects.requireNonNull(description);
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}
}

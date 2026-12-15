package org.formation.service;

import lombok.Data;

@Data
public class UserDto {

	private String login;
	private String password;

	public UserDto(String login, String password) {
		this.login = login;
		this.password = password;
	}
}

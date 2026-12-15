package org.formation.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import jakarta.annotation.PostConstruct;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Utilisateurs chargés depuis le fichier users.csv (login;password).
 */
@Service
public class UserDetailServiceImpl implements UserDetailsService {

	public static final String COMMA_DELIMITER = ";";

	private Map<String, UserDto> allUsers = new HashMap<>();

	@PostConstruct
	public void loadCsv() throws IOException, Exception {
		Resource resource = new ClassPathResource("users.csv", getClass().getClassLoader());

		try (BufferedReader br = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
			String line;
			while ((line = br.readLine()) != null) {
				String[] values = line.split(COMMA_DELIMITER);
				UserDto user = new UserDto(values[0], values[1]);
				allUsers.put(values[0], user);
			}
		}
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		UserDto user = allUsers.get(username);
		if (user == null) {
			throw new UsernameNotFoundException("Invalides login");
		}
		Set<GrantedAuthority> authorities = new HashSet<>();
		authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

		return new User(user.getLogin(), "{noop}" + user.getPassword(), authorities);
	}
}

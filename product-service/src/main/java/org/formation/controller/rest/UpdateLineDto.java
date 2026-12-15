package org.formation.controller.rest;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@Data
@Slf4j
public class UpdateLineDto {

	private final String SEPARATOR = ";";

	private String referenceProduit;
	private String referenceFournisseur;
	private int quantite;
	private boolean valid;

	public UpdateLineDto(String line) {
		try {
			String[] cols = line.split(SEPARATOR);
			setReferenceFournisseur(cols[0]);
			setReferenceProduit(cols[1]);
			setQuantite(Integer.parseInt(cols[2]));
			valid = true;
		} catch (Exception e) {
			log.error(e.toString());
			valid = false;
		}
		log.info("Update LineDto built : " + this);
	}
}

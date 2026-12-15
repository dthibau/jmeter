package org.formation.service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.persistence.EntityNotFoundException;

import org.formation.controller.rest.ResultImportDto;
import org.formation.controller.rest.UpdateLineDto;
import org.formation.model.FournisseurRepository;
import org.formation.model.Produit;
import org.formation.model.ProduitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ImportProduitService {

	@Autowired
	ProduitRepository produitRepository;

	@Autowired
	FournisseurRepository fournisseurRepository;

	public ResultImportDto importLines(List<UpdateLineDto> updateLines) {
		ResultImportDto ret = new ResultImportDto();

		for (UpdateLineDto line : updateLines) {
			ret.countProcessed++;
			if (!line.isValid()) {
				ret.countErrors++;
				ret.errorString.add("Ligne non Valide " + ret.countProcessed + " : " + line);
				continue;
			}
			try {
				Produit produit = produitRepository
						.findByReferenceAndFournisseur_Reference(line.getReferenceProduit(), line.getReferenceFournisseur())
						.orElseThrow(() -> new EntityNotFoundException());
				produit.setAvailability(produit.getAvailability() + line.getQuantite());
				produitRepository.save(produit);
				ret.countUpdated++;
				ret.updateString.add("Ajout de " + line.getQuantite() + " : Produit " + line.getReferenceProduit()
						+ " du fournisseur " + line.getReferenceFournisseur());
			} catch (EntityNotFoundException e) {
				ret.countErrors++;
				ret.errorString.add("Ligne non Valide " + ret.countProcessed + " : " + line);
			}
		}
		return ret;
	}

	public ResultImportDto importLines(String csvFile) {
		return importLines(_parseCSV(csvFile));
	}

	private List<UpdateLineDto> _parseCSV(String csvFile) {
		return Stream.of(csvFile.split("\n")).map(l -> new UpdateLineDto(l)).collect(Collectors.toList());
	}
}

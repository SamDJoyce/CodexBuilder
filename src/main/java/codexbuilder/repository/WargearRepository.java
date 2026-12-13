package codexbuilder.repository;

import java.util.List;
import java.util.Optional;

import codexbuilder.model.WargearDescription;

public interface WargearRepository {
	
	List<WargearDescription> findAll();
	
	Optional<WargearDescription> findById(Long id);
	
	WargearDescription save(WargearDescription wargear);
	
	void delete(WargearDescription wargear);
	
	List<String> findUsageDescriptions(Long wargearId);
}

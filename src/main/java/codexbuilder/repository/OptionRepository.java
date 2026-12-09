package codexbuilder.repository;

import java.util.List;

import codexbuilder.model.options.OptionChoice;

public interface OptionRepository {
	
	List<OptionChoice> findAll();
	
	OptionChoice findById(Long id);
	
	OptionChoice save(OptionChoice option);
	
	void delete(OptionChoice option);
	
	void initializeWargear(OptionChoice option);
	
}

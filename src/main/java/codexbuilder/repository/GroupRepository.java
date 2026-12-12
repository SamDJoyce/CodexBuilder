package codexbuilder.repository;

import java.util.List;

import codexbuilder.model.options.OptionGroup;

public interface GroupRepository {
	
	/**
	 * Retrieve all OptionGroups from the DB
	 * 
	 * @return a list of all OptionGroups in the DB
	 */
	List<OptionGroup> findAll();
	
	/**
	 * Retrieve an OptionGroup by its ID
	 * 
	 * @param id	OptionGroup ID
	 * @return		the corresponding OptionGroup
	 */
	OptionGroup findById(Long id);
	
	/**
	 * Save an OptionGroup.
	 * 
	 * @param group
	 * @return
	 */
	OptionGroup save(OptionGroup group);
	
	/**
	 * Delete an OptionGroup from the DB
	 * 
	 * @param group
	 */
	void delete (OptionGroup group);
	
}

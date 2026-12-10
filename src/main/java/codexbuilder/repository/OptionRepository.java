package codexbuilder.repository;

import java.util.List;

import codexbuilder.model.options.OptionChoice;

public interface OptionRepository {
	
	/**
	 * Retrieve all OptinChoices from the DB
	 * 
	 * @return	a list of all OptionChoices in the DB
	 */
	List<OptionChoice> findAll();
	
	/**
	 * Retrieve an OptionChoice by its ID
	 * 
	 * @param id	OptionChoice ID
	 * @return		the corresponding OptionChoice
	 */
	OptionChoice findById(Long id);
	
	/**
	 * Save an OptionChoice
	 * 
	 * @param option	the OptionChoice to be saved
	 * @return			the Optionchoice as saved in the DB
	 */
	OptionChoice save(OptionChoice option);
	
	/**
	 * Delete an OptionChoice from the DB
	 * 
	 * @param option	the OptionChoice to be deleted
	 */
	void delete(OptionChoice option);
	
	/**
	 * 
	 * @param option the OptionChoice to be intitialized
	 */
	void initializeComponents(OptionChoice option);

}

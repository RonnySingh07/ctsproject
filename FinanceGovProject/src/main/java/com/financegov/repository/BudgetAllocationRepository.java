//package com.financegov.repository;
//
//import java.util.List;
//
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import com.financegov.model.BudgetAllocation;
//
//public interface BudgetAllocationRepository extends JpaRepository<BudgetAllocation, Long> 
//{
//	
//	// these is dsl 
//	List<BudgetAllocation> findByProgramProgramId(Long programId);
//}

package com.financegov.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.financegov.model.BudgetAllocation;

public interface BudgetAllocationRepository extends JpaRepository<BudgetAllocation, Long> {

	// ✅ Already correct – keep this
	List<BudgetAllocation> findByProgramProgramId(Long programId);

	// ✅ ADDED – total allocated budget per program
	@Query("""
			    SELECT COALESCE(SUM(b.amount), 0)
			    FROM BudgetAllocation b
			    WHERE b.program.programId = :programId
			""")
	BigDecimal getTotalAllocatedByProgramId(@Param("programId") Long programId);
	
	
}
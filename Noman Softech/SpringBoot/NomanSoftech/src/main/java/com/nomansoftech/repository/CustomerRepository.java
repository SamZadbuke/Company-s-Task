package com.nomansoftech.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.nomansoftech.entities.Customer;
import com.nomansoftech.entities.Order;
import com.nomansoftech.entities.OrderItem;
import com.nomansoftech.entities.ProductSummary;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {
	
	 @Query("SELECT o FROM CustomerOrder o WHERE o.customerId = :customerId")
	    List<Order> findAllOrders(@Param("customerId") int customerId);

//	    @Query("SELECT i FROM CustomerOrderItem i WHERE i.orderId = :orderId")
//	    List<OrderItem> findOrderItemsByOrderId(@Param("orderId") int orderId);

	    @Modifying
	    @Transactional
	    @Query("UPDATE CustomerOrder o SET o.orderStatus = :status WHERE o.orderId = :orderId")
	    int updateOrderStatus(@Param("orderId") int orderId, @Param("status") String status);


	 @Query("SELECT s FROM ProductSummary s WHERE s.consumerId = :consumerId AND MONTH(s.date) = MONTH(CURRENT_DATE) AND YEAR(s.date) = YEAR(CURRENT_DATE)")
	    List<ProductSummary> findMonthlyByConsumerId(@Param("consumerId") int consumerId);

//	    @Query("SELECT s FROM ProductSummary s WHERE s.consumerId = :consumerId AND YEAR(s.date) = YEAR(CURRENT_DATE)")
//	    List<ProductSummary> findYearlyByConsumerId(@Param("consumerId") int consumerId);
	// In CustomerRepository.java
	 @Query("SELECT NEW com.nomansoftech.entities.ProductSummary(" +
	        "   COALESCE(c.id, -1), " + // Placeholder for categoryId
	        "   COALESCE(cat.name, 'Unknown'), " + // Placeholder for categoryName
	        "   SUM(co.totalAmount), " + // Placeholder for totalQuantityKg
	        "   'Yearly') " + // Period is fixed for yearly summary
	        "FROM CustomerOrder co " +
	        "WHERE co.userId = :consumerId " +
	        "AND YEAR(co.orderDate) = YEAR(CURRENT_DATE) " +
	        "GROUP BY co.userId") // Or by category, if you're pulling category data
	 List<ProductSummary> findYearlyByConsumerId(@Param("consumerId") int consumerId);

//	    @Query("SELECT s FROM ProductSummary s WHERE MONTH(s.date) = MONTH(CURRENT_DATE) AND YEAR(s.date) = YEAR(CURRENT_DATE)")
//	    List<ProductSummary> findMonthlyForAll();

	    @Query("SELECT NEW com.nomansoftech.entities.ProductSummary(" +
	           "   COALESCE(c.id, -1), " + // Placeholder for categoryId
	           "   COALESCE(cat.name, 'Unknown'), " + // Placeholder for categoryName
	           "   SUM(co.totalAmount), " + // Placeholder for totalQuantityKg
	           "   'Monthly') " + // Period is fixed for monthly summary
	           "FROM CustomerOrder co " +
	           // You need actual joins to get category details for proper aggregation
	           "WHERE MONTH(co.orderDate) = MONTH(CURRENT_DATE) " +
	           "AND YEAR(co.orderDate) = YEAR(CURRENT_DATE) " +
	           "GROUP BY COALESCE(c.id, -1), COALESCE(cat.name, 'Unknown')") // Group by category for overall summary
	    List<ProductSummary> findMonthlyForAll();

//	    @Query("SELECT s FROM ProductSummary s WHERE YEAR(s.date) = YEAR(CURRENT_DATE)")
//	    List<ProductSummary> findYearlyForAll();
	    
		/*
		 * @Query("SELECT NEW com.nomansoftech.entities.ProductSummary(" + // Use NEW
		 * keyword with full DTO path "c.categoryId, " + "c.categoryName, " +
		 * "SUM(p.quantityKg), " + // Assuming 'quantityKg' is a field in your Product
		 * entity "CAST(YEAR(p.createdAt) AS string)) " + // Assuming 'createdAt' in
		 * Product, casting year to string for DTO
		 * "FROM product_category p JOIN p.category c " + // Assuming Product has a
		 * ManyToOne relationship to Category
		 * "GROUP BY c.categoryId, c.categoryName, YEAR(p.createdAt)")
		 * List<ProductSummary> findYearlyForAll();
		 */
}

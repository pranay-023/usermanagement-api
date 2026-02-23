package com.example.usermanagement.dto;

import java.util.List;

public class PaginationResponseDTO <T>{

	   private List<T> data;
	   private int currentPage;
	   private int pageSize;
	   private long totalElements;
	   private int totalPages;
	   private boolean last;
	   
	   
	   public PaginationResponseDTO(
	            List<T> data,
	            int currentPage,
	            int pageSize,
	            long totalElements,
	            int totalPages,
	            boolean last) {
		   
		   
		   this.data = data;
		   this.currentPage = currentPage;
		   this.pageSize = pageSize;
		   this.totalElements = totalElements;
		   this.totalPages = totalPages;
		   this.last = last;
	   }


	   public List<T> getData() {
		   return data;
	   }


	  


	   public int getCurrentPage() {
		   return currentPage;
	   }


	  


	   public int getPageSize() {
		   return pageSize;
	   }


	  

	   public long getTotalElements() {
		   return totalElements;
	   }


	   


	   public int getTotalPages() {
		   return totalPages;
	   }


	  


	   public boolean isLast() {
		   return last;
	   }


	  
	   
	   
}

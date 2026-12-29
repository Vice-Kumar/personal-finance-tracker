package com.aditya.finance.category.controller;

import com.aditya.finance.category.dto.CategoryRequest;
import com.aditya.finance.category.entity.Category;
import com.aditya.finance.category.service.CategoryService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Display all categories belonging to logged-in user
    @GetMapping
    public String listCategories(Model model) {

        model.addAttribute(
                "categories",
                categoryService.getMyCategories()
        );

        return "category/list";
    }

    // Display category creation form
    @GetMapping("/new")
    public String showCreateForm(Model model) {

        model.addAttribute(
                "categoryRequest",
                new CategoryRequest()
        );

        return "category/form";
    }

    // Save new category
    @PostMapping
    public String createCategory(
            @Valid @ModelAttribute("categoryRequest")
            CategoryRequest request,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "category/form";
        }

        try {
            categoryService.createCategory(request);
        } catch (IllegalArgumentException ex) {

            bindingResult.reject(
                    "category.error",
                    ex.getMessage()
            );

            return "category/form";
        }

        return "redirect:/categories";
        }
    
        @GetMapping("/{id}/edit")
        public String showEditForm(
                @PathVariable Long id,
                Model model) {

            Category category = categoryService.getMyCategory(id);

            CategoryRequest request = new CategoryRequest();

            request.setName(category.getName());
            request.setType(category.getType());

            model.addAttribute("categoryRequest", request);
            model.addAttribute("categoryId", id);

            return "category/edit";
        }


		@PostMapping("/{id}/edit")
        public String updateCategory(
                @PathVariable Long id,
                @Valid @ModelAttribute("categoryRequest")
                CategoryRequest request,
                BindingResult bindingResult,
                Model model) {

            if (bindingResult.hasErrors()) {
                model.addAttribute("categoryId", id);
                return "category/edit";
            }

            try {
                categoryService.updateCategory(id, request);
            } catch (IllegalArgumentException ex) {

                bindingResult.reject(
                        "category.error",
                        ex.getMessage()
                );

                model.addAttribute("categoryId", id);

                return "category/edit";
            }

        
        return "redirect:/categories";
        
  }
		@PostMapping("/{id}/delete")
		public String deleteCategory(
		        @PathVariable Long id) {

		    categoryService.deleteCategory(id);

		    return "redirect:/categories";
		}
}
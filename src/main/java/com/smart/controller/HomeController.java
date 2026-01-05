package com.smart.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smart.dao.UserRepository;
import com.smart.entities.User;
import com.smart.helper.Message;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class HomeController {

	@Autowired
	private BCryptPasswordEncoder passwordEncoder;
	@Autowired
	private UserRepository userRepository;
	
	@RequestMapping("/")
	public String home(Model model)
	{
		model.addAttribute("title","Home - smart contact manager");
		
		return "home";
	}
	
	@RequestMapping("/about")
	public String about(Model model)
	{
		model.addAttribute("title","About - smart contact manager");
		
		return "about";
	}
	
	@RequestMapping("/signup")
	public String signup(Model model)
	{
		model.addAttribute("title","Register - smart contact manager");
		model.addAttribute("user", new User());
		return "signup";
	}
	
	//handler for registering user
	@PostMapping("/do_register")
	public String registerUser(@Valid @ModelAttribute("user") User user, BindingResult result1, @RequestParam(value="agreement", defaultValue="false") boolean agreement, Model model, HttpSession session, RedirectAttributes redirectAttributes)
	{
		try
		{
		
		if(!agreement)
		{
			System.out.println("you have not agreed the terms and condition");
			throw new Exception("you have not agreed the terms and condition");
		  
		}
		
		if(result1.hasErrors())
		{
			System.out.println("ERROR " +result1.toString());
			model.addAttribute("user", user);
			return "signup";
		}
		
		user.setRole("ROLE_USER");
		user.setEnabled(true);
		user.setImageUrl("default.png");
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		
		
		System.out.println("Agreement "+agreement);
		System.out.println("user "+user);
		
		User result=this.userRepository.save(user);
		model.addAttribute("user", new User());
		
		redirectAttributes.addFlashAttribute("message",
                new Message("Successfully Registered !!", "alert-success"));

		return "redirect:/signup";
	}
		
		catch (DataIntegrityViolationException e) {
	        // Duplicate entry (unique constraint violation)
			model.addAttribute("user", user);
	        redirectAttributes.addFlashAttribute("message",
	            new Message("Email already exists. Please use another email.", "alert-danger"));
	        return "redirect:/signup";
		}
		
		catch(Exception e)
		{
			e.printStackTrace();
			model.addAttribute("user", user);
			redirectAttributes.addFlashAttribute("message", new Message("something went wrong !!"+e.getMessage(),"alert-danger"));
			//session.removeAttribute("message");
			return "redirect:/signup";
		}
		
	}
	


//handler for custom login
	@GetMapping("/signin")
public String customLogin(Model model)
{
		model.addAttribute("title", "login page");
	return "login";
}

	 @GetMapping("/login-fail")
	    public String loginFail() {
	        return "login-fail"; // looks for login-fail.html or login-fail.jsp
	    }
	
}

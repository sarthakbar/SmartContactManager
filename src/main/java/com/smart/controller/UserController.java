package com.smart.controller;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.smart.dao.ContactRepository;
import com.smart.dao.UserRepository;
import com.smart.entities.Contact;
import com.smart.entities.User;
import com.smart.helper.Message;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {

	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private ContactRepository contactRepo;
	
	//method for adding common data to response
	@ModelAttribute
	public void addCommonData(Model model, Principal principal)
	{
		String userName=principal.getName();
		System.out.println("UserName: "+userName);
		//get the user using username(email)
		
		User user= userRepo.UsergetUserByUserName(userName);
		System.out.println("User"+user);
		
		model.addAttribute("user",user);
		
	}
	
	
	//dashboard home
	@RequestMapping("/index")
	public String dashboard(Model model, Principal principal)
	{
		model.addAttribute("title", "User Dashboard");
		return "normal/user_dashboard";
	}
	
	
	//open add form handler
	@GetMapping("/add-contact")
	public String openAddContactForm(Model model)
	{
		model.addAttribute("title", "Add contact");
		model.addAttribute("contact", new Contact());
		return "normal/add_contact_form";
	}
	
	//processing add contact form
	@PostMapping("/process-contact")
	public String processContact(@ModelAttribute Contact contact, @RequestParam("profileImage")MultipartFile file,Principal principal, 	HttpSession session)
	{
		try {
		String name=principal.getName();
		User user=this.userRepo.UsergetUserByUserName(name);
		
		//processing and uploading file
		if(file.isEmpty())
		{
			System.out.println("file is empty");
			contact.setImage("contact.png");
		}else
		{
			contact.setImage(file.getOriginalFilename());
//			File saveFile=new ClassPathResource("static/img").getFile();
//			Path path= Paths.get(saveFile.getAbsolutePath()+File.separator+file.getOriginalFilename());
			
			// Save into src/main/resources/static/img
			String uploadDir = "uploads/contacts";   // external folder
			File saveDir = new File(uploadDir);
			if (!saveDir.exists()) {
			    saveDir.mkdirs();
			}

			String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
			Path path = Paths.get(saveDir.getAbsolutePath(), fileName);
			Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

			contact.setImage(fileName);

			System.out.println("image is uploaded to src/main/resources/static/img");
			
          //  Files.copy(file.getInputStream(),path ,StandardCopyOption.REPLACE_EXISTING);
			
			//chatgpt code for save the img in static
			
//			String UPLOAD_DIR = "uploads/images";  // external folder
//			File saveDir = new File(UPLOAD_DIR);
            
//			if (!saveDir.exists()) {
//			    saveDir.mkdirs();
//			}
//
//			Path path = Paths.get(saveDir.getAbsolutePath(), file.getOriginalFilename());
//			Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
//			contact.setImage(file.getOriginalFilename());
			
			
            System.out.println("image is uploaded");
		}
		
		contact.setUser(user);
		
		user.getContacts().add(contact);
		
		this.userRepo.save(user);
		System.out.println("DATA "+contact);
		
		System.out.println("Added to the Database!!");
		
		//message success
		session.setAttribute("message", new Message("Your contact is added!! add more", "success"));
		
		
		}catch(Exception e)
		{
			System.out.println("Error"+e.getMessage());
			e.printStackTrace();
			session.setAttribute("message", new Message("Something went wrong !! try again", "danger"));
		}
		return "normal/add_contact_form";
	}
	
	//show contact handler
	//per page= 5[n]
	//current page=0 [page]
	
	
	@GetMapping("/show-contact/{page}")
	public String showContacts(@PathVariable("page") Integer page, Model m,Principal principal)
	{
		m.addAttribute("title","show user contacts");
		//sending contact list
		
		String userName=principal.getName();
		User user= this.userRepo.UsergetUserByUserName(userName);
		
		Pageable pageable=PageRequest.of(page, 3);
		
	    Page<Contact> contacts=this.contactRepo.findContactsByUser(user.getId(),pageable);
		
		m.addAttribute("contacts", contacts);
		m.addAttribute("currentpage",page);
		
		m.addAttribute("totalPages",contacts.getTotalPages());
		
		return "normal/show_contacts";
	}
	
}

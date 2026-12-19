package com.framingtools.rental.controller;
import com.framingtools.rental.model.RentalBooking;
import com.framingtools.rental.model.Equipment;
import com.framingtools.rental.model.UserAccount;
import com.framingtools.rental.repository.RentalBookingRepository;
import com.framingtools.rental.repository.UserAccountRepository;
import com.framingtools.rental.service.EquipmentService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
@Controller
public class WebController {
 private final EquipmentService equipment; private final RentalBookingRepository bookings;
 private final UserAccountRepository userAccounts;
 private final String adminUsername;
 private final String adminPassword;
 private static final String ADMIN_SESSION = "ADMIN_AUTHENTICATED";
 private static final String USER_SESSION = "USER_AUTHENTICATED";
 private static final String USER_NAME = "USER_NAME";
 public WebController(EquipmentService e,RentalBookingRepository b,
                      UserAccountRepository u,
                      @Value("${app.admin.username}") String adminUsername,
                      @Value("${app.admin.password}") String adminPassword){
  equipment=e;bookings=b;userAccounts=u;this.adminUsername=adminUsername;this.adminPassword=adminPassword;
 }
 private boolean authenticated(HttpSession session){return Boolean.TRUE.equals(session.getAttribute(USER_SESSION));}
 private String passwordHash(String password){
  try{
   var digest=MessageDigest.getInstance("SHA-256");
   return HexFormat.of().formatHex(digest.digest(password.getBytes(StandardCharsets.UTF_8)));
  }catch(Exception e){throw new IllegalStateException("Password hashing failed",e);}
 }
 @GetMapping("/register") public String register(HttpSession session){
  if(authenticated(session))return "redirect:/";
  return "register";
 }
 @PostMapping("/register") public String registerSubmit(@RequestParam String fullName,@RequestParam String email,
                                                       @RequestParam String phone,@RequestParam String password,
                                                       @RequestParam String confirmPassword, HttpSession session,Model m){
  email=email.trim().toLowerCase();
  if(fullName.trim().isEmpty()||email.isEmpty()||phone.trim().isEmpty()||password.isEmpty()){
   m.addAttribute("registerError","Please complete every field.");
   return "register";
  }
  if(!password.equals(confirmPassword)){
   m.addAttribute("registerError","Passwords do not match.");
   return "register";
  }
  if(password.length()<6){
   m.addAttribute("registerError","Password must be at least 6 characters.");
   return "register";
  }
  if(userAccounts.findByEmail(email).isPresent()){
   m.addAttribute("registerError","An account with this email already exists.");
   return "register";
  }
  var account=new UserAccount();
  account.setFullName(fullName.trim());account.setEmail(email);account.setPhone(phone.trim());
  account.setPasswordHash(passwordHash(password));
  userAccounts.save(account);
  session.setAttribute(USER_SESSION,true);session.setAttribute(USER_NAME,account.getFullName());
  return "redirect:/";
 }
 @GetMapping("/login") public String userLogin(HttpSession session){
  if(authenticated(session))return "redirect:/";
  return "login";
 }
 @PostMapping("/login") public String userLoginSubmit(@RequestParam String email,@RequestParam String password,
                                                       HttpSession session,Model m){
  var account=userAccounts.findByEmail(email.trim().toLowerCase());
  if(account.isEmpty()||!account.get().getPasswordHash().equals(passwordHash(password))){
   m.addAttribute("loginError","Invalid email or password.");
   return "login";
  }
  session.setAttribute(USER_SESSION,true);session.setAttribute(USER_NAME,account.get().getFullName());
  return "redirect:/";
 }
 @PostMapping("/logout") public String userLogout(HttpSession session){session.invalidate();return "redirect:/login";}
 @GetMapping("/") public String home(HttpSession session,Model m){
  if(!authenticated(session)&&!Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/login";
  m.addAttribute("equipment",equipment.all().stream().limit(6).toList());m.addAttribute("categories",equipment.categories());return "index";
 }
 @GetMapping("/tools") public String tools(HttpSession session,@RequestParam(required=false) String category,Model m){
  if(!authenticated(session)&&!Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/login";
  var list=equipment.all();if(category!=null&&!category.isBlank())list=list.stream().filter(x->category.equals(x.getCategory())).toList();
  m.addAttribute("equipment",list);m.addAttribute("categories",equipment.categories());m.addAttribute("selectedCategory",category);return "tools";}
 @GetMapping("/tools/{id}") public String detail(@PathVariable int id,HttpSession session,Model m){if(!authenticated(session)&&!Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/login";var item=equipment.find(id).orElse(null);if(item==null)return "redirect:/tools";m.addAttribute("tool",item);return "detail";}
 @GetMapping("/book/{id}") public String booking(@PathVariable int id,HttpSession session,Model m){if(!authenticated(session)&&!Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/login";var item=equipment.find(id).orElse(null);if(item==null)return "redirect:/tools";RentalBooking b=new RentalBooking();b.setEquipmentName(item.getName());m.addAttribute("booking",b);m.addAttribute("tool",item);return "booking";}
 @PostMapping("/book") public String submit(@Valid @ModelAttribute("booking") RentalBooking b,BindingResult result,HttpSession session,Model m){
  if(!authenticated(session)&&!Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/login";
  var tool=equipment.all().stream().filter(x->x.getName().equals(b.getEquipmentName())).findFirst().orElse(null);
  if(tool==null){result.rejectValue("equipmentName","invalid","Please select valid equipment.");}
  if(b.getStartDate()!=null&&b.getEndDate()!=null&&b.getEndDate().isBefore(b.getStartDate()))result.rejectValue("endDate","invalid","End date must be on or after start date.");
  if(result.hasErrors()){
   var available=equipment.all();
   if(available.isEmpty())return "redirect:/tools";
   m.addAttribute("tool",tool==null?available.get(0):tool);
   return "booking";
  }
  bookings.save(b);return "redirect:/booking-success";
 }
 @GetMapping("/booking-success") public String success(HttpSession session){if(!authenticated(session)&&!Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/login";return "success";}
 @GetMapping("/about") public String about(HttpSession session){if(!authenticated(session)&&!Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/login";return "about";}
 @GetMapping("/contact") public String contact(HttpSession session){if(!authenticated(session)&&!Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/login";return "contact";}
 @GetMapping("/admin/login") public String login(HttpSession session,Model m){
  if(Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/admin/bookings";
  return "admin-login";
 }
 @PostMapping("/admin/login") public String loginSubmit(@RequestParam String username,@RequestParam String password,
                                                       HttpSession session,Model m){
  if(adminUsername.equals(username)&&adminPassword.equals(password)){
   session.setAttribute(ADMIN_SESSION,true);
   return "redirect:/admin/bookings";
  }
  m.addAttribute("loginError","Invalid admin username or password.");
  return "admin-login";
 }
 @PostMapping("/admin/logout") public String logout(HttpSession session){session.invalidate();return "redirect:/admin/login";}
 @GetMapping("/admin/bookings") public String admin(HttpSession session,Model m){
  if(!Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/admin/login";
  m.addAttribute("bookings",bookings.findAll());
  return "admin-bookings";
 }
 @GetMapping("/admin/tools") public String adminTools(HttpSession session,Model m){
  if(!Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/admin/login";
  m.addAttribute("equipment",equipment.all());
  return "admin-tools";
 }
 @GetMapping("/admin/tools/new") public String newTool(HttpSession session,Model m){
  if(!Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/admin/login";
  m.addAttribute("tool",new Equipment());
  m.addAttribute("formAction","/admin/tools");
  m.addAttribute("pageTitle","Add equipment");
  return "admin-tool-form";
 }
 @GetMapping("/admin/tools/{id}/edit") public String editTool(@PathVariable int id,HttpSession session,Model m){
  if(!Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/admin/login";
  var tool=equipment.find(id).orElse(null);
  if(tool==null)return "redirect:/admin/tools";
  m.addAttribute("tool",tool);
  m.addAttribute("formAction","/admin/tools/"+id);
  m.addAttribute("pageTitle","Update equipment");
  return "admin-tool-form";
 }
 @PostMapping("/admin/tools") public String createTool(@Valid @ModelAttribute("tool") Equipment tool,BindingResult result,
                                                        HttpSession session,Model m){
  if(!Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/admin/login";
  if(result.hasErrors()){
   m.addAttribute("formAction","/admin/tools");
   m.addAttribute("pageTitle","Add equipment");
   return "admin-tool-form";
  }
  equipment.save(tool);
  return "redirect:/admin/tools";
 }
 @PostMapping("/admin/tools/{id}") public String updateTool(@PathVariable int id,@Valid @ModelAttribute("tool") Equipment tool,
                                                            BindingResult result,HttpSession session,Model m){
  if(!Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/admin/login";
  var existing=equipment.find(id).orElse(null);
  if(existing==null)return "redirect:/admin/tools";
  if(result.hasErrors()){
   m.addAttribute("formAction","/admin/tools/"+id);
   m.addAttribute("pageTitle","Update equipment");
   return "admin-tool-form";
  }
  existing.setName(tool.getName());existing.setCategory(tool.getCategory());existing.setPrice(tool.getPrice());
  existing.setUnit(tool.getUnit());existing.setImage(tool.getImage());existing.setDescription(tool.getDescription());
  existing.setStatus(tool.getStatus());
  equipment.save(existing);
  return "redirect:/admin/tools";
 }
 @PostMapping("/admin/tools/{id}/delete") public String deleteTool(@PathVariable int id,HttpSession session){
  if(!Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/admin/login";
  if(equipment.find(id).isPresent())equipment.delete(id);
  return "redirect:/admin/tools";
 }
 @PostMapping("/admin/bookings/{id}/status") public String status(@PathVariable Long id,@RequestParam String status,HttpSession session){
  if(!Boolean.TRUE.equals(session.getAttribute(ADMIN_SESSION)))return "redirect:/admin/login";
  var b=bookings.findById(id).orElseThrow();
  if(java.util.List.of("PENDING","CONFIRMED","COMPLETED","CANCELLED").contains(status))b.setStatus(status);
  bookings.save(b);return "redirect:/admin/bookings";
 }
}
package com.saurabh.expense_tracker.controller;

import com.saurabh.expense_tracker.dto.UserDto;
import com.saurabh.expense_tracker.entity.User;
import com.saurabh.expense_tracker.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
@Slf4j
public class LoginController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    @GetMapping
    public String index() {
        return "redirect:/user-login";
    }

    @GetMapping("/user-login")
    public String loginPage(Model model) {
        model.addAttribute("userDto", new UserDto());
        return "login";
    }

    /*@PostMapping("/process-login")
    public String login(@Valid UserDto userDto, HttpSession session, RedirectAttributes redirectAttributes) {
        log.info("Inside login method");
        try {
            UserDto user = userService.login(userDto.getUsername(), userDto.getPassword());
            if (user == null) {
                redirectAttributes.addFlashAttribute("error", "Invalid username or password");
                return "redirect:/user-login";
            }

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(userDto.getUsername(), userDto.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            session.setAttribute("loggedInUser", user);

            return "redirect:/dashboard";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Login failed: " + e.getMessage());
            return "redirect:/user-login";
        }
    }*/

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("userDto", new UserDto());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid UserDto userDto, Model model, RedirectAttributes redirectAttributes) {
        try {
            UserDto newUser = userService.createUser(userDto);
            redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.");
            return "redirect:/user-login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("userDto", userDto);
            return "register";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard() {
//        User user = (User) SecurityContextHolder
//                .getContext()
//                .getAuthentication()
//                .getPrincipal();
//
//        UserDto dto = new UserDto();
//        dto.setUsername(user.getUsername());
//        dto.setEmail(user.getEmail());
//        dto.setFullName(user.getFullName());
//
//        model.addAttribute("user", dto);
        return "dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/user-login";
    }

}

package com.momento.common.api;

import com.momento.common.exception.ResourceNotFoundException;
import com.momento.common.response.ApiResponse;
import com.momento.identity.api.request.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class HealthController {
    @GetMapping("health")
    public ResponseEntity<ApiResponse> health(){
       ApiResponse response = new ApiResponse("Momento", "UP", "Momento is Running");
       return  ResponseEntity.status(HttpStatus.OK).body(response);
    }
    @GetMapping("/testError")
    public ResponseEntity<ApiResponse> testError(){
        throw new ResourceNotFoundException("Video Not Found");
    }
    @PostMapping("/validation-test")
    public ResponseEntity<ApiResponse> validRegistration(@Valid @RequestBody RegisterRequest request){
        return ResponseEntity.ok().body(new ApiResponse("Momento",
                "SUCCESS",
                "Registration data is valid"));
    }
    @GetMapping("/protected")
    public ResponseEntity<String> protectedEndpoint(){
        return ResponseEntity.ok("JWT Authentication successful");
    }

}

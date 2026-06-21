/*alert("hello.../Welcome to my site")*/

/*$(function() {
	var $userRegister = $("#userRegister");
	$userRegister.validate({
		rules: {
			name: {
				required: true
				lettersonly:true
			}
		},
		messages: {
			name: {
				required: 'name required'
			}
		}
	})
})

jQuery.validator.addMethod('lettersonly', function(value, element) {
	return /^[^-\s][a-zA-Z_\s-]+$/.test(value); 

});*/

$(function() {
    var $userRegister = $("#userRegister");

    // Custom method for alphabetic characters and spaces only
    $.validator.addMethod('lettersonly', function(value, element) {
        return this.optional(element) || /^[a-zA-Z\s]+$/.test(value);
    }, "Please enter letters only");

    if ($userRegister.length) {
        $userRegister.validate({
            rules: {
                name: {
                    required: true,
                    lettersonly: true,
                    minlength: 3
                },
                mobileNumber: {
                    required: true,
                    digits: true,
                    minlength: 10,
                    maxlength: 10
                },
                email: {
                    required: true,
                    email: true,
					
                },
                address: {
                    required: true
                },
                city: {
                    required: true
                },
                state: {
                    required: true
                },
                pincode: {
                    required: true,
                    digits: true,
                    minlength: 6,
                    maxlength: 6
                },
                password: {
                    required: true,
                    minlength: 3
                },
                comfirmPassword: {
                    required: true,
                    equalTo: '[name="password"]'
                },
                img: {
                    required: true
                }
            },
            messages: {
                name: {
                    required: "Full name is required",
                    lettersonly: "Full name must contain only letters",
                    minlength: "Name must be at least 3 characters long"
                },
                mobileNumber: {
                    required: "Mobile number is required",
                    digits: "Please enter a valid mobile number",
                    minlength: "Mobile number must be exactly 10 digits",
                    maxlength: "Mobile number must be exactly 10 digits"
                },
                email: {
                    required: "Email address is required",
                    email: "Please enter a valid email address"
                },
                address: {
                    required: "Address is required"
                },
                city: {
                    required: "City is required"
                },
                state: {
                    required: "State is required"
                },
                pincode: {
                    required: "Pin-code is required",
                    digits: "Pin-code must contain only digits",
                    minlength: "Pin-code must be 6 digits",
                    maxlength: "Pin-code must be 6 digits"
                },
                password: {
                    required: "Password is required",
                    minlength: "Password must be at least 3 characters long"
                },
                comfirmPassword: {
                    required: "Please confirm your password",
                    equalTo: "Passwords do not match"
                },
                img: {
                    required: "Please upload a profile image"
                }
            },
            errorElement: 'span',
            errorPlacement: function (error, element) {
                error.addClass('text-danger');
                error.insertAfter(element);
            }
        });
    }
	// Reset Password Validation
	    var $resetPassword = $("#resetPassword");

	    if ($resetPassword.length) {
	        $resetPassword.validate({
	            rules: {
	                password: {
	                    required: true,
	                    minlength: 5
	                },
	                confirmPassword: { // Match with name="confirmPassword" in HTML
	                    required: true,
	                    equalTo: '[name="password"]'
	                }
	            },
	            messages: {
	                password: {
	                    required: "Please enter a new password",
	                    minlength: "Password must be at least 5 characters long"
	                },
	                confirmPassword: {
	                    required: "Please confirm your password",
	                    equalTo: "Passwords do not match"
	                }
	            },
	            errorElement: 'span',
	            errorPlacement: function (error, element) {
	                error.addClass('text-danger d-block mt-1');
	                error.insertAfter(element);
	            },
	            submitHandler: function(form) {
	                form.submit();
	            }
	        });
	    }
});
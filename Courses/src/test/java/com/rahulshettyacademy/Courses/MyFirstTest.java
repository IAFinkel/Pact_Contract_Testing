package com.rahulshettyacademy.Courses;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;

import com.rahulshettyacademy.controller.AllCourseData;
import com.rahulshettyacademy.repository.CoursesRepository;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.StateChangeAction;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;
import au.com.dius.pact.provider.junitsupport.loader.PactBrokerAuth;

//because the real provider shoul run for this test, need to configure on what port it will run
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
//Need to provide the name of the provider, exact the same as it was named in the consumer test file.
@Provider("CoursesCatalogue")

//provide the information of where is the contract file is stored
//@PactFolder("pacts")

//to use not the local folder but the Pact flow broker:
@PactBroker(url = "https://test/", authentication = @PactBrokerAuth(token = "test"))

public class MyFirstTest {
    // 1 step how to pass the port number to the test context:
    @LocalServerPort
    public int port;

    @Autowired
    CoursesRepository repository;

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    public void pactVerificationTest(PactVerificationContext context){
        context.verifyInteraction();
    }

    // 2 step how to pass the port number to the test context:
    @BeforeEach
    public void setup(PactVerificationContext context){
        context.setTarget(new HttpTestTarget("localhost", port));
    }

    //in case if the ask the provider about the data that is not yet exists, the test will fail. To avoid it, 
    //good practice is to insert this data to the provider before the test, and delete after the test is finished.
    
    //action = StateChangeAction.SETUP means that this method will be executed before the test.
    //value = "courses exists" - the name of the iteration for wich the setup should be executed (should match the name in the consumer test!)
    @State(value = "courses exists", action = StateChangeAction.SETUP)
    public void coursesExist(){

    }

    //action = StateChangeAction.TEARDOWN means that this method will be executed after the test.
    @State(value = "courses exists", action = StateChangeAction.TEARDOWN)
    public void coursesExistTearDown(){

    }

    
    //setup method for the Appium course test - insert a record in test
	//teardown - appium
	
	//   -  /getCourseName/Appium () -> {name -appium, id="", price ="}
	//      /getCourseName/A
    @State(value = "Course Appium exists", action = StateChangeAction.SETUP)
    public void appiumCoursesExist(){

    }

    @State(value = "Course Appium exists", action = StateChangeAction.TEARDOWN)
    public void appiumCoursesExistTearDown(){

    }

    //For the negative case - when the Appium course does not exists on the provider side we should acually implement the 
    //precondition and teardown states. The reason is that we are doing the actuall api call to the provider side, and Appium 
    //exists there, so the response will not match with the schema. So in orded the test to pass, we need first of all remove the Appium course from the provider.
    @State(value = "Course Appium not exists", action = StateChangeAction.SETUP)
    public void appiumCoursesDoNotExist(){
        //delete appium record
        Optional<AllCourseData> del = repository.findById("Appium");

        if(del.isPresent()){
            repository.deleteById("Appium");
        }

    }

    @State(value = "Course Appium not exists", action = StateChangeAction.TEARDOWN)
    public void appiumCoursesDoNotExistTearDown(){
        //add appium back to the DB

		 Optional<AllCourseData> del =repository.findById("Appium");//mock
	    	
		    if (!del.isPresent()) {
		    	
		    	AllCourseData allCourseData = new AllCourseData();
		    	allCourseData.setCourse_name("Appium");
		    	allCourseData.setCategory("mobile");
		    	allCourseData.setPrice(120);
		    	allCourseData.setId("12");
		    	repository.save(allCourseData);
		
	}

    }
}

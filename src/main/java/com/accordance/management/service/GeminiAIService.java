package com.accordance.management.service;

import com.accordance.management.entity.Department;
import com.accordance.management.entity.Employee;
import com.accordance.management.entity.Task;
import com.accordance.management.entity.Project;
import com.accordance.management.repository.DepartmentRepository;
import com.accordance.management.repository.EmployeeRepository;
import com.accordance.management.repository.TaskRepository;
import com.accordance.management.repository.ProjectRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class GeminiAIService {
    
    private final RestTemplate restTemplate;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Value("${gemini.api-key:}")
    private String apiKey;
    
    @Value("${gemini.api-url:https://generativelanguage.googleapis.com/v1/models/gemini-pro:generateContent}")
    private String apiUrl;
    
    /**
     * Validates API key on service initialization
     * Prevents application from starting without proper configuration
     */
    @PostConstruct
    public void validateApiKey() {
        if (apiKey == null || apiKey.isEmpty() || apiKey.equals("your-api-key-here")) {
            throw new IllegalStateException(
                "\n\n" +
                "╔════════════════════════════════════════════════════════════════╗\n" +
                "║  ⚠️  GEMINI API KEY NOT CONFIGURED!                            ║\n" +
                "╠════════════════════════════════════════════════════════════════╣\n" +
                "║  Please set the GEMINI_API_KEY environment variable.          ║\n" +
                "║                                                                ║\n" +
                "║  Get your API key at:                                         ║\n" +
                "║  https://makersuite.google.com/app/apikey                     ║\n" +
                "║                                                                ║\n" +
                "║  Then set it:                                                 ║\n" +
                "║  export GEMINI_API_KEY=\"your-key-here\"                        ║\n" +
                "║                                                                ║\n" +
                "║  Or create a .env file with:                                  ║\n" +
                "║  GEMINI_API_KEY=your-key-here                                 ║\n" +
                "╚════════════════════════════════════════════════════════════════╝\n"
            );
        }
        
        if (!apiKey.startsWith("AIza")) {
            throw new IllegalStateException(
                "Invalid Gemini API key format! Key should start with 'AIza'"
            );
        }
        
        System.out.println("✅ Gemini API key configured successfully");
    }

    @Transactional
    public List<Task> analyzeProjectAndGenerateTasks(String projectDescription) {
        try {
            // Create or get project
            Project project = new Project();
            project.setName("AI Generated Project");
            project.setDescription(projectDescription);
            project = projectRepository.save(project);
            
            // Build context
            String departmentsAndMembers = buildDepartmentContext();
            String roleDescriptions = buildRoleDescriptions();
            
            // Build prompt
            String prompt = buildPrompt(departmentsAndMembers, roleDescriptions, projectDescription);
            
            // Call Gemini API
            String jsonResponse = callGeminiAPI(prompt);
            
            // Parse response and create tasks
            List<Task> tasks = parseAndCreateTasks(jsonResponse, project);
            
            return tasks;
        } catch (Exception e) {
            throw new RuntimeException("Failed to analyze project: " + e.getMessage(), e);
        }
    }
    
    private String buildDepartmentContext() {
        List<Department> departments = departmentRepository.findAll();
        StringBuilder sb = new StringBuilder();
        
        for (Department dept : departments) {
            sb.append("Department: ").append(dept.getName()).append("\n");
            List<Employee> employees = employeeRepository.findByDepartmentId(dept.getId());
            for (Employee emp : employees) {
                sb.append("  - ").append(emp.getName())
                  .append(" (ID: ").append(emp.getId())
                  .append(", Role: ").append(emp.getRole())
                  .append(", Specialty: ").append(emp.getSpecialty())
                  .append(")\n");
            }
        }
        
        return sb.toString();
    }
    
    private String buildRoleDescriptions() {
        return """
        Frontend Developer: UI/UX implementation, React/Angular/Vue, responsive design
        Backend Developer: API development, database design, server-side logic
        Full-Stack Developer: End-to-end feature development
        DevOps Engineer: CI/CD, deployment, infrastructure
        QA Engineer: Testing, quality assurance, bug tracking
        Designer: UI/UX design, prototypes, visual assets
        Project Manager: Planning, coordination, stakeholder management
        Marketing Specialist: Content, campaigns, analytics
        Sales Representative: Client relations, demos, deal closure
        HR Manager: Recruitment, onboarding, employee relations
        """;
    }
    
    private String buildPrompt(String deptContext, String roleDesc, String description) {
        // Get today's date in YYYY-MM-DD format
        String today = LocalDate.now().toString();
        
        return String.format("""
        You are an expert Scrum Master and IT Project Manager. Your task is to analyze a high-level project description and break it down into smaller, actionable user stories/tickets for a Scrum board. You must delegate these tasks to the rightful person in charge based on their specific specialty within their department.
        
        Here are the available departments and their specialist members:
        %s
        
        Here is a detailed breakdown of each specialist's role:
        %s
        
        Based on the following project description, generate a list of tasks. For each task, you must provide:
        1. A clear 'title'.
        2. A detailed 'description' of the work required.
        3. The most appropriate 'suggestedDepartment' based on the specialty required (e.g., 'Software' for UI work, 'Marketing' for SEO).
        4. The ID of the person in charge ('suggestedAssigneeId'). This ID MUST match the person responsible for that specialty.
        5. A reasonable 'suggestedDueDate' in 'YYYY-MM-DD' format, based on today's date: %s.
        6. A 'priority' level ('Low', 'Medium', or 'High') based on the task's perceived urgency and importance to the overall project.
        7. An estimate for 'storyPoints'. This should be an integer from the Fibonacci sequence (1, 2, 3, 5, 8, 13) representing the complexity and effort.
        
        Project Description:
        %s
        
        Rigorously follow the specialties when assigning tasks. For example, any UI/UX work MUST go to the specialist with UI/UX expertise in the Design department. Any task related to cloud infrastructure or DevOps MUST go to the DevOps specialist in the Software/Operations department.
        
        Provide your output as a JSON array of objects, strictly following this schema:
        [
          {
            "title": "Clear task title",
            "description": "Detailed description of work required",
            "suggestedDepartment": "Department name",
            "suggestedAssigneeId": 1,
            "suggestedDueDate": "YYYY-MM-DD",
            "priority": "Low|Medium|High",
            "storyPoints": 1|2|3|5|8|13
          }
        ]
        
        CRITICAL RULES:
        - Return ONLY the JSON array, no markdown formatting, no code blocks, no additional text
        - priority must be EXACTLY: Low, Medium, or High (case-sensitive)
        - storyPoints must be EXACTLY one of: 1, 2, 3, 5, 8, 13
        - suggestedAssigneeId must match an actual employee ID from the departments list above
        - suggestedDueDate format must be: YYYY-MM-DD
        - suggestedDepartment must match an existing department name exactly
        - Generate at least 8-12 tasks to cover the full project scope
        """, deptContext, roleDesc, today, description);
    }
    
    private String callGeminiAPI(String prompt) throws Exception {
        String url = apiUrl + "?key=" + apiKey;
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        Map<String, Object> requestBody = new HashMap<>();
        Map<String, Object> content = new HashMap<>();
        Map<String, String> part = new HashMap<>();
        part.put("text", prompt);
        content.put("parts", List.of(part));
        requestBody.put("contents", List.of(content));
        
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        
        ResponseEntity<String> response = restTemplate.exchange(
            url, HttpMethod.POST, entity, String.class
        );
        
        // Parse Gemini response
        JsonNode root = objectMapper.readTree(response.getBody());
        JsonNode candidates = root.path("candidates");
        if (candidates.isArray() && candidates.size() > 0) {
            JsonNode content1 = candidates.get(0).path("content");
            JsonNode parts = content1.path("parts");
            if (parts.isArray() && parts.size() > 0) {
                String text = parts.get(0).path("text").asText();
                // Extract JSON from markdown code blocks if present
                if (text.contains("```json")) {
                    text = text.substring(text.indexOf("```json") + 7);
                    text = text.substring(0, text.indexOf("```"));
                } else if (text.contains("```")) {
                    text = text.substring(text.indexOf("```") + 3);
                    text = text.substring(0, text.indexOf("```"));
                }
                return text.trim();
            }
        }
        
        throw new RuntimeException("Invalid Gemini API response");
    }
    
    private List<Task> parseAndCreateTasks(String jsonResponse, Project project) throws Exception {
        JsonNode tasksArray = objectMapper.readTree(jsonResponse);
        List<Task> tasks = new ArrayList<>();
        
        for (JsonNode taskNode : tasksArray) {
            Task task = new Task();
            task.setTitle(taskNode.path("title").asText());
            task.setDescription(taskNode.path("description").asText());
            
            // Parse priority - handle both "High" and "HIGH" formats
            String priorityStr = taskNode.path("priority").asText().toUpperCase();
            task.setPriority(Task.Priority.valueOf(priorityStr));
            
            task.setStoryPoints(taskNode.path("storyPoints").asInt());
            task.setStatus(Task.TaskStatus.PENDING);
            task.setProject(project);
            
            // Parse due date
            String dueDateStr = taskNode.path("suggestedDueDate").asText();
            if (!dueDateStr.isEmpty()) {
                task.setSuggestedDueDate(LocalDate.parse(dueDateStr));
            }
            
            // Assign department by name
            String deptName = taskNode.path("suggestedDepartment").asText();
            departmentRepository.findByName(deptName).ifPresent(task::setSuggestedDepartment);
            
            // Assign employee by ID
            Long assigneeId = taskNode.path("suggestedAssigneeId").asLong();
            employeeRepository.findById(assigneeId).ifPresent(task::setAssignee);
            
            tasks.add(taskRepository.save(task));
        }
        
        return tasks;
    }
}
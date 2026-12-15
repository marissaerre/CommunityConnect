
/*
 * Marissa Herrera
 * November 21, 2026
 * COP2800 – Project 2: Community Connect
 *
 * Tracks road and sanitation requests and lets users search,
 * update, and remove them or view summary statistics.
 */

	import java.util.ArrayList;
	import java.util.Scanner;

	public class CommunityConnect {
	    public static void main(String[] args) {
	        Scanner input = new Scanner(System.in);
	        ArrayList<ServiceRequest> requests = new ArrayList<>();
	        boolean running = true;

	        while (running) {
	            printMenu();
	            String choice = input.nextLine().trim();

	            switch (choice) {
	                case "1":
	                	addRequest(input, requests);
	                	break;
	                case "2":
	                	viewRequests(requests);
	                	break;
	                case "3":
	                	searchRequest(input, requests);
	                	break;
	                case "4":
	                	updateRequest(input, requests);
	                	break;
	                case "5":
	                	removeRequest(input, requests);
	                	break;
	                case "6":
	                    viewStatistics(requests);
	                    break;
	                case "7":
	                    running = false;
	                    break;
	                default:
	                    System.out.println("Invalid choice. Enter a number from 1 to 7.");
	            }
	        }

	        input.close();
	    }

	    // Displays the available actions each time the menu repeats.
	    private static void printMenu() {
	        System.out.println("\n========================================");
	        System.out.println("           COMMUNITYCONNECT");
	        System.out.println("========================================");
	        System.out.println("1. Add Request");
	        System.out.println("2. View All Requests");
	        System.out.println("3. Search Request");
	        System.out.println("4. Update Request");
	        System.out.println("5. Remove Request");
	        System.out.println("6. View Statistics");
	        System.out.println("7. Exit");
	        System.out.print("Enter your choice: ");
	    }
	    private static void addRequest(Scanner input, ArrayList<ServiceRequest> requests) {
	        try {
	            System.out.println("\nSelect Request Type:");
	            System.out.println("1. Road");
	            System.out.println("2. Sanitation");

	            int type = readInt(input, "Enter choice: ");
	            if (type != 1 && type != 2) {
	                System.out.println("Invalid request type. Enter 1 or 2.");
	                return;
	            }

	            System.out.print("Enter requester name: ");
	            String name = input.nextLine().trim();
	            System.out.print("Enter location: ");
	            String location = input.nextLine().trim();
	            System.out.print("Enter description: ");
	            String description = input.nextLine().trim();
	            int days = readInt(input, "Enter days reported: ");
	            int severity = readInt(input, "Enter severity (1-3): ");

	            ServiceRequest request;
	            if (type == 1) {
	                String condition = readCategory(input, "Road Condition:",
	                        new String[] {"POTHOLE", "SIDEWALK", "ROAD DAMAGE"});
	                request = new RoadRequest(name, location, description,
	                        days, severity, condition);
	            } else {
	                String sanitationType = readCategory(input, "Sanitation Type:",
	                        new String[] {"TRASH", "ILLEGAL DUMPING", "WASTE"});
	                request = new SanitationRequest(name, location, description,
	                        days, severity, sanitationType);
	            }

	            if (requests.contains(request)) {
	                System.out.println("Warning: A similar request already exists.");
	                System.out.print("Add this request anyway? (Y/N): ");
	                if (!input.nextLine().trim().equalsIgnoreCase("Y")) {
	                    return;
	                }
	            }

	            requests.add(request);
	            System.out.println("Request #" + request.getRequestId() + " created successfully.");
	            System.out.println("Priority: " + request.getPriority());
	            System.out.println("Status: " + request.getStatus());
	        } catch (NumberFormatException e) {
	            System.out.println("Invalid input. Enter a whole number.");
	        } catch (IllegalArgumentException e) {
	            System.out.println(e.getMessage());
	        }
	    }

	    // Reads the whole line before converting it to a number.
	    private static int readInt(Scanner input, String prompt) {
	        System.out.print(prompt);
	        return Integer.parseInt(input.nextLine().trim());
	    }

	    // Displays numbered choices and returns the selected category label.
	    private static String readCategory(Scanner input, String heading, String[] choices) {
	        System.out.println("\n" + heading);
	        for (int i = 0; i < choices.length; i++) {
	            System.out.println((i + 1) + ". " + choices[i]);
	        }

	        int choice = readInt(input, "Enter choice: ");
	        if (choice < 1 || choice > choices.length) {
	            throw new IllegalArgumentException("Invalid category choice.");
	        }
	        return choices[choice - 1];
	    }

	    // Java calls the correct toString() for each request type.
	    private static void viewRequests(ArrayList<ServiceRequest> requests) {
	        if (requests.isEmpty()) {
	            System.out.println("No service requests are available.");
	            return;
	        }

	        System.out.println("\nCOMMUNITY REQUESTS");
	        for (ServiceRequest request : requests) {
	            request.refreshPriority();
	            System.out.println(request.toString());
	            System.out.println("----------------------------------------");
	        }
	    }
	    private static int findRequestIndex(ArrayList<ServiceRequest> requests, int id) {
	        for (int i = 0; i < requests.size(); i++) {
	            if (requests.get(i).getRequestId() == id) {
	                return i;
	            }
	        }
	        return -1;
	    }

	    // Asks for an ID and displays the matching request.
	    private static void searchRequest(Scanner input, ArrayList<ServiceRequest> requests) {
	        try {
	            int id = readInt(input, "Enter Request ID: ");
	            int index = findRequestIndex(requests, id);

	            if (index == -1) {
	                System.out.println("Request not found.");
	                return;
	            }

	            System.out.println(requests.get(index).toString());
	        } catch (NumberFormatException e) {
	            System.out.println("Invalid input. Enter a whole number.");
	        }
	    }
	    private static void updateRequest(Scanner input, ArrayList<ServiceRequest> requests) {
	        try {
	            int id = readInt(input, "Enter Request ID: ");
	            int index = findRequestIndex(requests, id);

	            if (index == -1) {
	                System.out.println("Request not found.");
	                return;
	            }

	            ServiceRequest request = requests.get(index);
	            System.out.println("1. Update Location");
	            System.out.println("2. Update Description");
	            System.out.println("3. Update Severity");
	            System.out.println("4. Update Status");

	            int choice = readInt(input, "Enter choice: ");
	            switch (choice) {
	                case 1:
	                    System.out.print("Enter new location: ");
	                    request.setLocation(input.nextLine());
	                    break;
	                case 2:
	                    System.out.print("Enter new description: ");
	                    request.setDescription(input.nextLine());
	                    break;
	                case 3:
	                    int severity = readInt(input, "Enter new severity (1-3): ");
	                    request.setSeverity(severity);
	                    request.refreshPriority();
	                    break;
	                case 4:
	                    System.out.print("Enter status (REPORTED, IN PROGRESS, or RESOLVED): ");
	                    request.setStatus(input.nextLine());
	                    break;
	                default:
	                    System.out.println("Invalid choice. Enter a number from 1 to 4.");
	                    return;
	            }

	            System.out.println("Request updated successfully.");
	        } catch (NumberFormatException e) {
	            System.out.println("Invalid input. Enter a whole number.");
	        } catch (IllegalArgumentException e) {
	            System.out.println(e.getMessage());
	        }
	    }
	    private static void removeRequest(Scanner input, ArrayList<ServiceRequest> requests) {
	        try {
	            int id = readInt(input, "Enter Request ID: ");
	            int index = findRequestIndex(requests, id);

	            if (index == -1) {
	                System.out.println("Request not found.");
	                return;
	            }

	            requests.remove(index);
	            System.out.println("Request #" + id + " removed successfully.");
	        } catch (NumberFormatException e) {
	            System.out.println("Invalid input. Enter a whole number.");
	        }
	    }

	    // Counts priorities, request types, and resolved requests in one pass.
	    private static void viewStatistics(ArrayList<ServiceRequest> requests) {
	        int high = 0;
	        int medium = 0;
	        int low = 0;
	        int road = 0;
	        int sanitation = 0;
	        int resolved = 0;

	        for (ServiceRequest request : requests) {
	            switch (request.getPriority()) {
	                case "HIGH":
	                    high++;
	                    break;
	                case "MEDIUM":
	                    medium++;
	                    break;
	                case "LOW":
	                    low++;
	                    break;
	            }

	            if (request instanceof RoadRequest) {
	                road++;
	            } else if (request instanceof SanitationRequest) {
	                sanitation++;
	            }

	            if (request.getStatus().equals("RESOLVED")) {
	                resolved++;
	            }
	        }
	        System.out.println("\nREQUEST STATISTICS");
	        System.out.println("Total Requests: " + requests.size());
	        System.out.println("High Priority: " + high);
	        System.out.println("Medium Priority: " + medium);
	        System.out.println("Low Priority: " + low);
	        System.out.println("Road Requests: " + road);
	        System.out.println("Sanitation Requests: " + sanitation);
	        System.out.println("Resolved Requests: " + resolved);
	    }
	}




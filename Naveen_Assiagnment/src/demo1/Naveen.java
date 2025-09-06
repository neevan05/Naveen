package demo1;
import java.util.*;



//Abstract Claim class
abstract class Claim {
 private String claimId;
 private String bagTag;
 private double claimAmount;
 private String status;

 public Claim(String claimId, String bagTag, double claimAmount) {
     this.claimId = claimId;
     this.bagTag = bagTag;
     this.claimAmount = claimAmount;
     this.status = "Pending";
 }

 public abstract double settleClaim();

 public String getClaimId() { return claimId; }
 public String getBagTag() { return bagTag; }
 public double getClaimAmount() { return claimAmount; }
 public String getStatus() { return status; }
 public void setStatus(String status) { this.status = status; }
}

//Loss claim
class LossClaim extends Claim {
 public LossClaim(String claimId, String bagTag, double claimAmount) {
     super(claimId, bagTag, claimAmount);
 }

 @Override
 public double settleClaim() {
     setStatus("Settled");
     return getClaimAmount();
 }
}

//Damage claim
class DamageClaim extends Claim {
 public DamageClaim(String claimId, String bagTag, double claimAmount) {
     super(claimId, bagTag, claimAmount);
 }

 @Override
 public double settleClaim() {
     setStatus("Settled");
     return getClaimAmount() * 0.5;
 }
}

//Passenger
class Passenger {
 private String paxId;
 private String name;
 private String flightNo;
 private String contact;
 private List<Claim> claims;

 public Passenger(String paxId, String name, String flightNo, String contact) {
     this.paxId = paxId;
     this.name = name;
     this.flightNo = flightNo;
     this.contact = contact;
     this.claims = new ArrayList<>();
 }

 public String getPaxId() { return paxId; }
 public String getName() { return name; }
 public String getFlightNo() { return flightNo; }
 public String getContact() { return contact; }

 public void addClaim(Claim claim) {
     claims.add(claim);
 }

 public List<Claim> getClaims() {
     return claims;
 }
}

//Checkpoint
class Checkpoint {
 private String id;
 private String name;
 private Date timestamp;

 public Checkpoint(String id, String name) {
     this.id = id;
     this.name = name;
     this.timestamp = new Date();
 }

 public String getId() { return id; }
 public String getName() { return name; }
 public Date getTimestamp() { return timestamp; }

 @Override
 public String toString() {
     return name + " at " + timestamp;
 }
}

//Baggage
class Baggage {
 private String bagTag;
 private double weight;
 private Passenger owner;
 private List<Checkpoint> routeHistory;
 private String status;

 public Baggage(String bagTag, double weight, Passenger owner) {
     this.bagTag = bagTag;
     this.weight = weight;
     this.owner = owner;
     this.routeHistory = new ArrayList<>();
     this.status = "Checked-in";
 }

 public String getBagTag() { return bagTag; }
 public double getWeight() { return weight; }
 public Passenger getOwner() { return owner; }
 public String getStatus() { return status; }
 public void setStatus(String status) { this.status = status; }

 public void addCheckpoint(Checkpoint cp) {
     routeHistory.add(cp);
 }

 public List<Checkpoint> getRouteHistory() {
     return routeHistory;
 }
}

//Baggage Service
class BaggageService {
 private Map<String, Baggage> baggageRegistry;

 public BaggageService() {
     baggageRegistry = new HashMap<>();
 }

 public void registerBag(Baggage bag) {
     baggageRegistry.put(bag.getBagTag(), bag);
     System.out.println("Bag registered with tag: " + bag.getBagTag());
 }

 public void updateMovement(String bagTag, String checkpointId, String checkpointName) {
     Baggage bag = baggageRegistry.get(bagTag);
     if (bag != null) {
         Checkpoint cp = new Checkpoint(checkpointId, checkpointName);
         bag.addCheckpoint(cp);
         bag.setStatus("In-Transit");
         System.out.println("Bag " + bagTag + " moved through " + checkpointName);
     }
 }

 public void locateBag(String bagTag) {
     Baggage bag = baggageRegistry.get(bagTag);
     if (bag != null) {
         System.out.println("Bag " + bagTag + " Status: " + bag.getStatus());
         System.out.println("Route History: " + bag.getRouteHistory());
     } else {
         System.out.println("Bag not found!");
     }
 }

 public void raiseClaim(Passenger pax, String bagTag, String type, double amount) {
     Claim claim;
     String claimId = "CLM" + new Random().nextInt(1000);

     if (type.equalsIgnoreCase("loss")) {
         claim = new LossClaim(claimId, bagTag, amount);
     } else {
         claim = new DamageClaim(claimId, bagTag, amount);
     }

     pax.addClaim(claim);
     System.out.println("Claim raised: " + claimId + " for Bag: " + bagTag + " Type: " + type);
 }

 public void processClaims(Passenger pax) {
     for (Claim c : pax.getClaims()) {
         if (c.getStatus().equals("Pending")) {
             double payout = c.settleClaim(); // Polymorphism
             System.out.println("Claim " + c.getClaimId() + " settled. Payout: " + payout);
         }
     }
 }
}

//Main class
public class Naveen {
 public static void main(String[] args) {
     Passenger p1 = new Passenger("PAX101", "Alice", "AI202", "alice@mail.com");
     Baggage bag1 = new Baggage("BAG1001", 23.5, p1);

     BaggageService service = new BaggageService();
     service.registerBag(bag1);

     service.updateMovement("BAG1001", "C1", "Check-in");
     service.updateMovement("BAG1001", "S1", "Security");
     service.updateMovement("BAG1001", "L1", "Loading");

     service.locateBag("BAG1001");

     service.raiseClaim(p1, "BAG1001", "loss", 5000);
     service.raiseClaim(p1, "BAG1001", "damage", 2000);

     service.processClaims(p1);
 }
}



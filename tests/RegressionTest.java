import model.*;
import service.*;
import java.time.*;
import java.util.*;
public class RegressionTest {
 static int passed=0;
 static void check(boolean ok,String name){if(!ok) throw new AssertionError(name); passed++; System.out.println("PASS: "+name);}
 static void reject(Runnable r,String message){try{r.run();throw new AssertionError("Accepted: "+message);}catch(IllegalStateException e){check(e.getMessage().contains(message),message);}}
 public static void main(String[] args)throws Exception{
  AcademicDataService data=new AcademicDataService(); data.initialize();
  RegistrationService reg=new RegistrationService(); reg.initialize(data.getSections());
  Student s=new Student("20240001","Test","test@example.com","hash");
  Section a=data.getSections().get(0), b=data.getSections().get(1), c=data.getSections().get(2);
  check(!a.getMeetingSlots().isEmpty(),"Meeting slots loaded from CSV");
  reject(()->reg.registerCourse("dup",s,b),"already registered");
  for(Enrollment e:reg.getStudentEnrollments(s)) if(e.isEnrolled()) reg.dropCourse(s,e);
  CourseCatalogService cat=new CourseCatalogService(); cat.addPrerequisite("C003","C002");
  reject(()->reg.registerCourse("pre",s,data.getSections().get(3)),"Missing prerequisite");
  Enrollment first=reg.registerCourse("first",s,a);
  check(reg.countEnrolledStudents(a)==1,"Seat count after registration");
  c.addMeetingSlot(new MeetingSlot("testslot",c.getSectionId(),a.getMeetingSlots().get(0).getDayOfWeek(),a.getMeetingSlots().get(0).getStartTime(),a.getMeetingSlots().get(0).getEndTime()));
  reject(()->reg.registerCourse("conflict",s,c),"Timetable conflict");
  b.getCourse().setCredits(19); reject(()->reg.registerCourse("credit",s,data.getSections().get(4)),"Maximum semester credits");
  b.getCourse().setCredits(3);
  reg.dropCourse(s,first); check(reg.countEnrolledStudents(a)==0,"Seat count after drop");
  reg.initialize(data.getSections()); check(reg.countEnrolledStudents(a)==0,"Drop persisted after reload");
  a.setCapacity(1); reg.registerCourse("full1",s,a); reject(()->reg.registerCourse("full2",s,a),"Section is full");
  Semester closed=new Semester("closed","Closed",LocalDate.now().minusDays(10),LocalDate.now().minusDays(1),LocalDate.now().minusDays(10),LocalDate.now().minusDays(2),LocalDate.now().minusDays(1));
  reject(()->reg.registerCourse("closed",s,new Section("closed",a.getCourse(),closed,5)),"Registration period is closed");
  AuthenticationService auth=new AuthenticationService();auth.initialize();check(auth.login("registrar@university.com","wrong").isEmpty(),"Wrong password rejected");
  System.out.println("TOTAL: "+passed);
 }
}

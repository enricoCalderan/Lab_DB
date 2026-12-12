public class PortalTest {

   // enable this to make pretty printing a bit more compact
   private static final boolean COMPACT_OBJECTS = false;

   // This class creates a portal connection and runs a few operation

   public static void main(String[] args) {
      try{
         PortalConnection c = new PortalConnection();

         // Write your tests here. Add/remove calls to pause() as desired.
         // Use println instead of prettyPrint to get more compact output (if your raw JSON is already readable)

         System.out.println("Valid unregister");
         System.out.println(c.unregister("2222222222", "CCC333"));
         pause();

         System.out.println("Invalid unregister (already unregistered)");
         System.out.println(c.unregister("2222222222", "CCC333"));
         pause();

         System.out.println("Invalid unregister (course doesn't exist)");
         System.out.println(c.unregister("2222222222", "XXX999"));
         pause();

         System.out.println("Invalid unregister (student doesn't exist)");
         System.out.println(c.unregister("0000000000", "CCC333"));


         /*prettyPrint(c.getInfo("2222222222"));
         pause();

         System.out.println(c.register("2222222222", "CCC333"));
         pause();

         prettyPrint(c.getInfo("2222222222"));*/




      } catch (ClassNotFoundException e) {
         System.err.println("ERROR!\nYou do not have the Postgres JDBC driver (e.g. postgresql-42.2.18.jar) in your runtime classpath!");
      } catch (Exception e) {
         e.printStackTrace();
      }
   }



   public static void pause() throws Exception{
     System.out.println("PRESS ENTER");
     while(System.in.read() != '\n');
   }

   // This is a truly horrible and bug-riddled hack for printing JSON.
   // It is used only to avoid relying on additional libraries.
   // If you are a student, please avert your eyes.
   public static void prettyPrint(String json){
      System.out.println(json);
   }

   public static void breakline(int indent){
     System.out.println();
     for(int i = 0; i < indent; i++)
       System.out.print(" ");
   }
}
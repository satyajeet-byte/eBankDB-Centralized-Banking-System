import com.ebankdb.model.*;
import java.math.BigDecimal;
import java.beans.Introspector;
import java.util.Arrays;
public class ModelSmoke {
 public static void main(String[] args) throws Exception {
  Class<?>[] models={Account.class,AuditLog.class,Beneficiary.class,Branch.class,Customer.class,Employee.class,FixedDeposit.class,Manager.class,Transaction.class,User.class};
  for(Class<?> c:models){c.getConstructor().newInstance(); for(var p:Introspector.getBeanInfo(c,Object.class).getPropertyDescriptors()){if(p.getReadMethod()==null||p.getWriteMethod()==null)throw new AssertionError(c.getName()+" "+p.getName());}}
  FixedDeposit fd=new FixedDeposit(); fd.setInterestRateDecimal(new BigDecimal("6.80")); if(!fd.getInterestRateDecimal().equals(new BigDecimal("6.80"))||fd.getInterestRate()!=6.8)throw new AssertionError(); fd.setInterestRate(7.25); if(fd.getInterestRateDecimal().compareTo(new BigDecimal("7.25"))!=0)throw new AssertionError();
  Transaction t=new Transaction(); t.setDestinationAcc(null); if(t.getDestinationAcc()!=null)throw new AssertionError(); t.setDestinationAcc(2); if(t.getDestinationAcc()!=2)throw new AssertionError();
  User u=new User(); if(u.getPassword()!=null)throw new AssertionError();
  System.out.println("PASS: 10 JavaBean constructors/properties, exact FD rate, nullable destination, default credential-free user");
 }
}

package jndi;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Connection;

public class JDBCTest {

    public static void main(String[] args) throws ClassNotFoundException, SQLException  {
        String URL="jdbc:mysql://127.0.0.1:3306/wuya?useUnicode=true&characterEncoding=utf-8";
        String USER="root";
        String PASSWORD="123456";
        Class.forName("com.mysql.jdbc.Driver");
        Connection conn=DriverManager.getConnection(URL, USER, PASSWORD);
        Statement st=conn.createStatement();
        ResultSet rs=st.executeQuery("select * from users where id =1 ");
        while(rs.next()){
            System.out.println(
                    "name:"+rs.getString("name")+"\n"
                    +"password:"+rs.getString("password"));
        }
        rs.close();
        st.close();
        conn.close();
    }


    /**
     * JNDI方式通过数据源连接数据库
     * @throws SQLException
     * @throws NamingException
     */
    public void jndiConnet() throws SQLException, NamingException {
        Context ctx=new InitialContext();
        Object datasourceRef=ctx.lookup("java:jdbc/mydatasource");
        DataSource ds=(DataSource)datasourceRef;
        Connection conn=ds.getConnection();

        Statement st=conn.createStatement();
        ResultSet rs=st.executeQuery("select * from users where id =1 ");
        while(rs.next()){
            System.out.println(
                    "name:"+rs.getString("name")+"\n"
                            +"password:"+rs.getString("password"));
        }
        rs.close();
        st.close();
        conn.close();
    }


}
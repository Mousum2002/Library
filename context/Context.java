package context;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.ArrayList;
import java.util.List;

import controller.LibraryController;
import view.LibraryView;

public class Context
{

//	private static Context instance;

//	private static final String URL = "jdbc:postgresql://localhost:5432/library_db";
//	private static final String USER = "mousum";
//	private static final String PASSWORD = ""; // no pass
//
//	public static final LibraryController LIBRARY_CONTROLLER = new LibraryController();
//	public static final LibraryView LIBRARY_VIEW = new LibraryView();

	private final List<Object> dependencies = new ArrayList<Object>();

	private Context()
	{
		try
		{
			String URL1 = "jdbc:postgresql://localhost:5432/library_db";
			String USER2 = "mousum";
			String PASSWORD3 = "";
			Connection conn = DriverManager.getConnection(URL1, USER2, PASSWORD3);
			dependencies.add(conn);
			
			dependencies.add(new LibraryController());
			dependencies.add(new LibraryView());
		} catch (Exception e)
		{
			System.err.println(e.getMessage());
		}
	}

//	private static final  Connection CONNECTION; 

	private static class ContextHolder
	{
		private static final Context INSTANCE = new Context();
	}

	public static Context getInstance()
	{ return ContextHolder.INSTANCE; }

	public static <T> T getDependency(Class<T> a)
	{
		Context ctx = ContextHolder.INSTANCE;
		for (Object o : ctx.dependencies)
		{
			if (a.isInstance(o))
			{
				return a.cast(o);
			}
		}
		return null;
	}

//	public static Connection getConnection()
//	{
//		if (connection != null)
//		{
//			return connection;
//		}
//		synchronized (Context.class)
//		{
//			if (connection != null)
//			{
//				return connection;
//			}
//			try
//			{
//				connection = DriverManager.getConnection(URL, USER, PASSWORD);
//				return connection;
//			} catch (Exception e)
//			{
//				System.err.println(e.getMessage());
//				return null;
//			}
//		}

}

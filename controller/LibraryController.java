package controller;

import com.generation.library.Console;

import Services.BookServices;
import Services.csvLoader;
import view.LibraryView;

public class LibraryController
{
	public static void menuloop()
	{
		int cmd;

		do
		{
			LibraryView.showMenu();
			cmd = Console.readInt();

			switch (cmd)
			{
			case 1:
				BookServices.addBook(java.util.Optional.empty());
				break;
			case 2:
				BookServices.sellBook(LibraryView.askIsbn());
				break;
			case 3:
				BookServices.infoBooks(LibraryView.askIsbn());
				break;
			case 4:
				
//				csvLoader.setbookcsv("/Users/mousum/Documents/office work/JAVAESERCISSIO/csv_db_library/updatedb.csv");
				csvLoader csvmethod = new csvLoader();
				Thread csvThread = new Thread(csvmethod);
				csvThread.start();
				break;
			case 5:
				Console.print("Uscita");
				break;
			default:
				Console.print("Comando non valido");
			}

		} while (cmd != 5);

	}

	public static void loadCsv()
	{

	}
}

package com.shforegoer.sim.controller;

import com.sun.javafx.application.PlatformImpl;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;

/**
 *
 */
public class Console extends OutputStream {

	private TextArea console;
	
	private MenuItem clearAllMI = new MenuItem("Clear Console");
	
	private StringBuilder cache = new StringBuilder();

	/**
	 * Constructor
	 */
	public Console() {
		this(new TextArea());
	}
	
	/**
	 * @param console
	 */
	public Console(TextArea console) {
		this.console = console;
		this.console.setEditable(false);
		this.console.setContextMenu(new ContextMenu());
		this.clearAllMI.setOnAction(evt -> {
			this.console.setText("");
		});
		this.console.getContextMenu().getItems().add(clearAllMI);
		PrintStream ps = new PrintStream(this) ;
		System.setOut(ps);
		System.setErr(ps);
	}

	
	/**
	 * @return the console
	 */
	public TextArea getConsole() {
		return console;
	}

	StringBuilder sb = new StringBuilder();
	
	/**
	 * @param valueOf
	 */
	public void appendText(String valueOf) {
		PlatformImpl.runAndWait(() -> console.appendText(valueOf));
	}

	/* (non-Javadoc)
	 * @see java.io.OutputStream#write(int)
	 */
	public void write(int b) throws IOException {
		String str = String.valueOf((char) b);
		this.cache.append(str);
		if ("\n".equalsIgnoreCase(str) || "\r\n".equalsIgnoreCase(str)) {
			appendText(this.cache.toString());
			this.cache.delete(0, this.cache.length());
		} else if (this.cache.length() > 800) {
			this.cache.append("\r\n");
			appendText(this.cache.toString());
			this.cache.delete(0, this.cache.length());
		}
	}

	public void flush() throws IOException {
		if (this.cache.length() > 0) {
			appendText(this.cache.toString());
		}
	}

	public void close() throws IOException {
		if (this.cache.length() > 0) {
			appendText(this.cache.toString());
		}
	}

}

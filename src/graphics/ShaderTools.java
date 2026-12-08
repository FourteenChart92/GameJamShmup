package graphics;

import java.util.Scanner;

import java.io.File;
import java.io.FileNotFoundException;

import java.nio.*;

import org.lwjgl.*;
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import org.lwjgl.system.*;

import static org.lwjgl.glfw.Callbacks.*;
import static org.lwjgl.glfw.GLFW.*;

import static org.lwjgl.opengl.GL30.*;

import static org.lwjgl.system.MemoryStack.*;
import static org.lwjgl.system.MemoryUtil.*;

public class ShaderTools
{
	public static int loadShader(File shaderFile, int type)
	{
		try
		{	
			Scanner fileScanner = new Scanner(shaderFile);
			String shaderSource = "";
			
			while(fileScanner.hasNextLine())
			{
				shaderSource = shaderSource + fileScanner.nextLine() + "\n";
			}
			
			int shader = glCreateShader(type);
			glShaderSource(shader, shaderSource);
			glCompileShader(shader);
			
			String infoLog = glGetShaderInfoLog(shader, 512);
			System.out.println("Shader " + shaderFile.getName() + " compilation log:");
			System.out.println(infoLog);
			
			return shader;
		}
		catch(FileNotFoundException e)
		{
			e.printStackTrace();
		}
		
		return -1;
	}
	
	public static int loadShader(String directory, int type)
	{
		return loadShader(new File(directory), type);
	}
	
	public static int createDefaultVertexShader()
	{
		String vertexShaderSource =
			"#version 330 core" +
			"\nlayout (location = 0) in vec3 aPos;" +
			"\nvoid main()" +
			"\n{" +
			"\ngl_Position = vec4(aPos.x, aPos.y, aPos.z, 1.0);" +
			"\n}"
		;
		
		int vertexShader = glCreateShader(GL_VERTEX_SHADER);
		glShaderSource(vertexShader, vertexShaderSource);
		glCompileShader(vertexShader);
		
		return vertexShader;
	}
	
	public static int createDefaultFragmentShader()
	{
		String fragmentShaderSource =
			"#version 330 core" +
			"\nout vec4 FragColor;" +
			"\nvoid main()" +
			"\n{" +
			"\nFragColor = vec4(1.0f, 0.5f, 0.2f, 1.0f);" +
			"\n}"
		;
		
		int fragmentShader = glCreateShader(GL_FRAGMENT_SHADER);
		glShaderSource(fragmentShader, fragmentShaderSource);
		glCompileShader(fragmentShader);
		
		return fragmentShader;
	}
}
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

import java.util.concurrent.TimeUnit;

import java.io.IOException;

import java.nio.*;

import java.awt.Toolkit;
import java.awt.GraphicsEnvironment;
import java.awt.Color;
import java.awt.Font;

import java.awt.image.BufferedImage;

import org.lwjgl.*;
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import org.lwjgl.system.*;

import org.joml.*;

import java.lang.Math;

import graphics.*;

import graphics.models.*;

import graphics.lights.*;

import graphics.gui.*;

import audio.AudioMedium;

import game.*;
import game.two.*;
import game.three.*;

import data.areas.*;

import data.entities.*;
import data.entities.projectiles.*;
import data.entities.ships.*;


import static org.lwjgl.glfw.Callbacks.*;
import static org.lwjgl.glfw.GLFW.*;

import static org.lwjgl.opengl.GL40.*;

import static org.lwjgl.system.MemoryStack.*;
import static org.lwjgl.system.MemoryUtil.*;

import static game.Game.*;

public class Main
{
	public static final double FPS = 60.0;
	
	Render render;
	Scene scene;
	Decoder decoder;
	
	Area area;
	
	AudioMedium audio = new AudioMedium();
	
	public void processInput(long window, float dt)
	{
		if(glfwGetKey(window, GLFW_KEY_W) == GLFW_PRESS)
		{
			area.processInput(GLFW_KEY_W);
		}
		if(glfwGetKey(window, GLFW_KEY_S) == GLFW_PRESS)
		{
			area.processInput(GLFW_KEY_S);
		}
		if(glfwGetKey(window, GLFW_KEY_A) == GLFW_PRESS)
		{
			area.processInput(GLFW_KEY_A);
		}
		if(glfwGetKey(window, GLFW_KEY_D) == GLFW_PRESS)
		{
			area.processInput(GLFW_KEY_D);
		}
		if(glfwGetKey(window, GLFW_KEY_SPACE) == GLFW_PRESS)
		{
			area.processInput(GLFW_KEY_SPACE);
		}
		if(glfwGetKey(window, GLFW_KEY_1) == GLFW_PRESS)
		{
			area.processInput(GLFW_KEY_1);
		}
		if(glfwGetKey(window, GLFW_KEY_2) == GLFW_PRESS)
		{
			area.processInput(GLFW_KEY_2);
		}
		if(glfwGetKey(window, GLFW_KEY_3) == GLFW_PRESS)
		{
			area.processInput(GLFW_KEY_3);
		}
	}
	
	double sensitivity = 0.1;
	
	double lastX = 500;
	double lastY = 500;
	
	boolean firstMouse = true;
	boolean rightClicking = false;
	
	GLFWCursorPosCallbackI processCursor = new GLFWCursorPosCallbackI()
	{
		@Override
		public void invoke(long window, double xpos, double ypos)
		{	
			if(firstMouse)
			{
				lastX = xpos;
				lastY = ypos;
				firstMouse = false;
			}
			
			double xoffset = xpos - lastX;
			double yoffset = lastY - ypos;
			
			if(glfwGetMouseButton(window, GLFW_MOUSE_BUTTON_RIGHT) == GLFW_PRESS)
				rightClicking = true;
			else if(glfwGetMouseButton(window, GLFW_MOUSE_BUTTON_RIGHT) == GLFW_RELEASE)
				rightClicking = false;
			
			if(rightClicking)
			{
				xoffset *= sensitivity;
				yoffset *= sensitivity;
				
				scene.camera.addYaw((float) xoffset);
				scene.camera.addPitch((float) yoffset);
				
				lastX = xpos;
				lastY = ypos;
			}
			else
			{
				lastX = xpos;
				lastY = ypos;
			}
		}
	};
	
	GLFWMouseButtonCallbackI clickCallback = new GLFWMouseButtonCallbackI()
	{
		@Override
		public void invoke(long window, int button, int action, int mods)
		{
			double[] x = new double[1];
			double[] y = new double[1];
			glfwGetCursorPos(window, x, y);
			
			int ypos = (int) y[0];
			int xpos = (int) x[0];
		}
	};
	
	public void start()
	{
		long startTime = System.currentTimeMillis();
		
		scene = new Scene();
		render = new Render(0, 0, (int) GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDisplayMode().getWidth(), (int) GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDisplayMode().getHeight(), glfwGetPrimaryMonitor(), FPS, processCursor, clickCallback, "OpenGL Testing");
		render.setScene(scene);
		decoder = new Decoder(scene);
		scene.setDecoder(decoder);
		setScene(scene);
		setAudio(audio);
		area = new TestArea();
		setArea(area);
		
		scene.setAmbientLight(new LightColor(0.5f, 0.5f, 0.5f));
		scene.setDirLight(new DirLight(new Vector3f(0.0f, -1.0f, 0.0f), new LightColor(0.7f, 0.7f, 0.7f), new LightColor(0.25f, 0.25f, 0.25f)));
		
		Model3D container = decoder.importModel("container/container.rsr");
		container.getNode("container").setTransform(new Matrix4f().translate(-26.5f, 0.0f, 0.0f).scale(1.0f, 100.0f, 100.0f));
		scene.addModel(container);
		
		Model3D container2 = decoder.importModel("container/container.rsr");
		container2.getNode("container").setTransform(new Matrix4f().translate(26.5f, 0.0f, 0.0f).scale(1.0f, 100.0f, 100.0f));
		scene.addModel(container2);
		
		/*
			Model3D container = decoder.importModel("container/container.rsr");
			container.getNode("container").setTransform(new Matrix4f().translate(0.0f, 1.0f, 0.0f).scale(100.0f, 1.0f, 100.0f));
			scene.addModel(container);
			
			Model3D chihiroModel = decoder.importModel("chihirofujisaki/chihirofujisaki.rsr");
			chihiroModel.getNode("body").setTransform(new Matrix4f().scale(0.025f, 0.025f, 0.025f));
			scene.addModel(chihiroModel);
			
			audio.playSound(snoopSound);
		*/
		
		long tt = (long) (1000000000.0 / FPS);
		double dt = (double) tt / 1000000000.0;
		System.out.println(dt);
		long st = System.nanoTime();
		long et = System.nanoTime();
		
		while(!glfwWindowShouldClose(render.window))
		{
			st = System.nanoTime();
			
			processInput(render.window, (float) dt);
			update(dt);
			
			render.update();
			
			et = System.nanoTime();
			
			sleepNano(java.lang.Math.max(tt - (et - st), 10000));
		}
	}
	
	byte frameCount = 0;
	
	public void update(double dt)
	{
		area.update(dt);
		
		/*
			frameCount++;
		
			if (frameCount == 120) {
				frameCount = 0;
				audio.playSound(snoopSound);
			}
		*/
	}
	
	public void sleep(int ms)
	{
		try
		{
			TimeUnit.MILLISECONDS.sleep(ms);
		}
		catch(InterruptedException e){}
	}
	
	public void sleepNano(long ns)
	{
		try
		{
			TimeUnit.NANOSECONDS.sleep(ns);
		}
		catch(InterruptedException e){}
	}
	
	public static void main(String[] args)
	{
		try
		{
			new Main().start();
		}
		catch(Throwable t)
		{
			t.printStackTrace();
		}
	}
}

/*
	Gordon Freeman was here
	
	- Goku
*/
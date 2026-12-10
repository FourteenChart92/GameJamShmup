package graphics;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

import java.util.concurrent.TimeUnit;

import java.nio.*;

import java.awt.Color;
import java.awt.Toolkit;

import org.lwjgl.*;
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import org.lwjgl.system.*;

import org.joml.*;

import java.lang.Math;

import graphics.Scene.LightHandler;

import graphics.models.*;

import graphics.lights.*;

import graphics.gui.*;

import static org.lwjgl.glfw.Callbacks.*;
import static org.lwjgl.glfw.GLFW.*;

import static org.lwjgl.opengl.GL40.*;

import static org.lwjgl.system.MemoryStack.*;
import static org.lwjgl.system.MemoryUtil.*;

public class Render
{
	public static final float SCREEN_WIDTH = (float) Toolkit.getDefaultToolkit().getScreenSize().getWidth();
	public static final float SCREEN_HEIGHT = (float) Toolkit.getDefaultToolkit().getScreenSize().getHeight();
	
	int x, y, width, height;
	double fps;
	Scene scene;
	String title;
	
	public Color background = new Color(0.0f, 0.0f, 0.0f);
	
	int shader3D;
	int shader2D;
	
	Matrix4f view;
	Matrix4f projection;
	
	float[] viewArray;
	float[] projectionArray;
	
	PointLight[] pointLights;
	List<Integer> availablePointIndices;
	int highestPointIndex;
	
	SpotLight[] spotLights;
	List<Integer> availableSpotIndices;
	int highestSpotIndex;
	
	public long window;
	
	GLFWFramebufferSizeCallbackI resizeCallbackI = new GLFWFramebufferSizeCallbackI()
	{
		@Override
		public void invoke(long window, int width, int height)
		{
			glViewport(0, 0, width, height);
			
			projection = new Matrix4f().perspective((float) java.lang.Math.toRadians(45), (float) width / (float) height, 0.1f, 1000.0f);
			projection.get(projectionArray);
			
			glUseProgram(shader3D);
			int projectionLoc = glGetUniformLocation(shader3D, "projection");
			glUniformMatrix4fv(projectionLoc, false, projectionArray);
		}
	};
	
	public Render(int x, int y, int width, int height, long monitor, double fps, GLFWCursorPosCallbackI cursorCallback, GLFWMouseButtonCallbackI clickCallback, String title)
	{
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		this.fps = fps;
		this.title = title;
		
		pointLights = new PointLight[128];
		availablePointIndices = new ArrayList<Integer>();
		highestPointIndex = 0;
		
		spotLights = new SpotLight[16];
		availableSpotIndices = new ArrayList<Integer>();
		highestSpotIndex = 0;
		
		if(!init())
		{
			return;
		}
		
		window = glfwCreateWindow(width, height, title, monitor, NULL);
		
		glfwWindowHint(GLFW_ALPHA_BITS, 8);
		
		glfwSetFramebufferSizeCallback(window, GLFWFramebufferSizeCallback.create(resizeCallbackI));
		glfwSetCursorPosCallback(window, GLFWCursorPosCallback.create(cursorCallback));
		glfwSetMouseButtonCallback(window, GLFWMouseButtonCallback.create(clickCallback));
		glfwSetWindowPos(window, x, y);
		
		glfwMakeContextCurrent(window);
		glfwSwapInterval(1);
		glfwShowWindow(window);
		//glfwSetInputMode(window, GLFW_CURSOR, GLFW_CURSOR_DISABLED);
		
		glfwSetWindowMonitor(window, monitor, x, y, width, height, (int) fps);
		
		GL.createCapabilities();
		
		glViewport(0, 0, width, height);
		glEnable(GL_DEPTH_TEST);
		glEnable(GL_BLEND);
		glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
		
		int vertexShader3D = ShaderTools.loadShader("./src/graphics/shaders/VertexShader3D.glsl", GL_VERTEX_SHADER);
		int fragmentShader3D = ShaderTools.loadShader("./src/graphics/shaders/FragmentShader3D.glsl", GL_FRAGMENT_SHADER);
		shader3D = addShader(vertexShader3D, fragmentShader3D);
		
		glDeleteShader(vertexShader3D);
		glDeleteShader(fragmentShader3D);
		
		int vertexShader2D = ShaderTools.loadShader("./src/graphics/shaders/VertexShader2D.glsl", GL_VERTEX_SHADER);
		int fragmentShader2D = ShaderTools.loadShader("./src/graphics/shaders/FragmentShader2D.glsl", GL_FRAGMENT_SHADER);
		shader2D = addShader(vertexShader2D, fragmentShader2D);
		
		glDeleteShader(vertexShader2D);
		glDeleteShader(fragmentShader2D);
		
		glUseProgram(shader3D);
		
		view = new Matrix4f();
		viewArray = new float[16];
		view.get(viewArray);
		
		projection = new Matrix4f().perspective((float) java.lang.Math.toRadians(45), (float) width / (float) height, 0.1f, 100.0f);
		projectionArray = new float[16];
		projection.get(projectionArray);
		
		glUseProgram(shader3D);
		int projectionLoc = glGetUniformLocation(shader3D, "projection");
		glUniformMatrix4fv(projectionLoc, false, projectionArray);
		
		viewLoc = glGetUniformLocation(shader3D, "view");
		glUniformMatrix4fv(viewLoc, false, viewArray);
		modelLoc = glGetUniformLocation(shader3D, "model");
		
		materialDiffuseLoc = glGetUniformLocation(shader3D, "material.diffuse");
		glUniform1i(materialDiffuseLoc, 0);
		
		materialSpecularLoc = glGetUniformLocation(shader3D, "material.specular");
		glUniform1i(materialSpecularLoc, 1);
		
		materialEmissionLoc = glGetUniformLocation(shader3D, "material.emission");
		glUniform1i(materialEmissionLoc, 2);
		
		materialShininessLoc = glGetUniformLocation(shader3D, "material.shininess");
		
		viewPosLoc = glGetUniformLocation(shader3D, "viewPos");
		glUniform3f(viewPosLoc, 0.0f, 0.0f, 0.0f);
		
		dirLightDirectionLoc = glGetUniformLocation(shader3D, "dirLight.direction");
		dirLightDiffuseLoc = glGetUniformLocation(shader3D, "dirLight.diffuse");
		dirLightSpecularLoc = glGetUniformLocation(shader3D, "dirLight.specular");
		
		ambientLightLoc = glGetUniformLocation(shader3D, "ambientLight");
		
		glUseProgram(shader2D);
		
		labelTransformLoc = glGetUniformLocation(shader2D, "labelTransform");
		labelTextureLoc = glGetUniformLocation(shader2D, "labelTexture");
		
		{
			float[] labelVertices =
			{
				-0.5f, 0.5f, 0.0f, 0.0f,
				-0.5f, -0.5f, 0.0f, 1.0f,
				0.5f, -0.5f, 1.0f, 1.0f,
				0.5f, 0.5f, 1.0f, 0.0f
			};
			
			int[] labelIndices =
			{
				0, 1, 2,
				0, 3, 2
			};
			
			labelVao = glGenVertexArrays();
			int labelVbo = glGenBuffers();
			int labelEbo = glGenBuffers();
			glBindVertexArray(labelVao);
			
			glBindBuffer(GL_ARRAY_BUFFER, labelVbo);
			glBufferData(GL_ARRAY_BUFFER, labelVertices, GL_STATIC_DRAW);
			
			glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, labelEbo);
			glBufferData(GL_ELEMENT_ARRAY_BUFFER, labelIndices, GL_STATIC_DRAW);
			
			glVertexAttribPointer(0, 2, GL_FLOAT, false, Float.BYTES * 4, 0);
			glEnableVertexAttribArray(0);
			
			glVertexAttribPointer(1, 2, GL_FLOAT, false, Float.BYTES * 4, Float.BYTES * 2);
			glEnableVertexAttribArray(1);
			
			glBindVertexArray(0);
			glBindBuffer(GL_ARRAY_BUFFER, 0);
			glBindBuffer(GL_ELEMENT_ARRAY_BUFFER , 0);
		}
	}
	
	private boolean init()
	{
		if(!glfwInit())
		{
			System.err.println("Failed to initialize GLFW");
			glfwTerminate();
			
			return false;
		}
		
		GLFWErrorCallback.createPrint(System.err).set();
		
		glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
		glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
		glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
		glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
		glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
		glfwWindowHint(GLFW_DECORATED, GLFW_FALSE);
		
		return true;
	}
	
	private int addShader(int vertexShader, int fragmentShader)
	{	
		int shaderProgram = glCreateProgram();
		
		glAttachShader(shaderProgram, vertexShader);
		glAttachShader(shaderProgram, fragmentShader);
		glLinkProgram(shaderProgram);
		
		return shaderProgram;
	}
	
	public void setScene(Scene scene)
	{
		this.scene = scene;
		
		LightHandler lights = new LightHandler()
		{
			@Override
			public int addPointLight(PointLight light)
			{
				return addPointLightI(light);
			}
			
			@Override
			public boolean removePointLight(PointLight light)
			{
				return removePointLightI(light);
			}
			
			@Override
			public boolean removePointLight(int lightIndex)
			{
				return removePointLightI(lightIndex);
			}
			
			@Override
			public void updatePointLight(PointLight light)
			{
				updatePointLightI(light);
			}
			
			@Override
			public void updatePointLight(int lightIndex)
			{
				updatePointLightI(lightIndex);
			}
			
			@Override
			public void clearPointLights()
			{
				clearPointLightsI();
			}
			
			@Override
			public int addSpotLight(SpotLight light)
			{
				return addSpotLightI(light);
			}
			
			@Override
			public boolean removeSpotLight(SpotLight light)
			{
				return removeSpotLightI(light);
			}
			
			@Override
			public boolean removeSpotLight(int lightIndex)
			{
				return removeSpotLightI(lightIndex);
			}
			
			@Override
			public void updateSpotLight(SpotLight light)
			{
				updateSpotLightI(light);
			}
			
			@Override
			public void updateSpotLight(int lightIndex)
			{
				updateSpotLightI(lightIndex);
			}
			
			@Override
			public void setDirLight(DirLight light)
			{
				setDirLightI(light);
			}
			
			@Override
			public void setAmbientLight(LightColor ambient)
			{
				setAmbientLightI(ambient);
			}
		};
		
		scene.lights = lights;
	}
	
	private int addPointLightI(PointLight light)
	{
		glUseProgram(shader3D);
		
		if(highestPointIndex == pointLights.length)
		{
			return -1;
		}
		
		if(availablePointIndices.size() == 0)
		{
			pointLights[highestPointIndex] = light;
			
			String lightPrefix = "pointLights[" + highestPointIndex + "]";
			
			highestPointIndex += 1;
			
			int lightPositionLoc = glGetUniformLocation(shader3D, lightPrefix + ".position");
			int lightDiffuseLoc = glGetUniformLocation(shader3D, lightPrefix + ".diffuse");
			int lightSpecularLoc = glGetUniformLocation(shader3D, lightPrefix + ".specular");
			int lightConstantLoc = glGetUniformLocation(shader3D, lightPrefix + ".constant");
			int lightLinearLoc = glGetUniformLocation(shader3D, lightPrefix + ".linear");
			int lightQuadraticLoc = glGetUniformLocation(shader3D, lightPrefix + ".quadratic");
			int numPointLightsLoc = glGetUniformLocation(shader3D, "numPointLights");
			
			glUseProgram(shader3D);
			
			glUniform3f(lightPositionLoc, (float) light.position.x, (float) light.position.y, (float) light.position.z);
			glUniform3f(lightDiffuseLoc, (float) light.diffuse.r, (float) light.diffuse.g, (float) light.diffuse.b);
			glUniform3f(lightSpecularLoc, (float) light.specular.r, (float) light.specular.g, (float) light.specular.b);
			glUniform1f(lightConstantLoc, (float) light.constant);
			glUniform1f(lightLinearLoc, (float) light.linear);
			glUniform1f(lightQuadraticLoc, (float) light.quadratic);
			glUniform1i(numPointLightsLoc, highestPointIndex);
			
			return highestPointIndex - 1;
		}
		else
		{	
			int lowestIndex = pointLights.length;
			
			for(int i = 0; i < availablePointIndices.size(); i += 1)
			{
				lowestIndex = Math.min(lowestIndex, availablePointIndices.get(i));
			}
			
			availablePointIndices.remove(Integer.valueOf(lowestIndex));
			
			pointLights[lowestIndex] = light;
			
			String lightPrefix = "pointLights[" + lowestIndex + "]";
			
			int lightPositionLoc = glGetUniformLocation(shader3D, lightPrefix + ".position");
			int lightDiffuseLoc = glGetUniformLocation(shader3D, lightPrefix + ".diffuse");
			int lightSpecularLoc = glGetUniformLocation(shader3D, lightPrefix + ".specular");
			int lightConstantLoc = glGetUniformLocation(shader3D, lightPrefix + ".constant");
			int lightLinearLoc = glGetUniformLocation(shader3D, lightPrefix + ".linear");
			int lightQuadraticLoc = glGetUniformLocation(shader3D, lightPrefix + ".quadratic");
			
			glUseProgram(shader3D);
			
			glUniform3f(lightPositionLoc, (float) light.position.x, (float) light.position.y, (float) light.position.z);
			glUniform3f(lightDiffuseLoc, (float) light.diffuse.r, (float) light.diffuse.g, (float) light.diffuse.b);
			glUniform3f(lightSpecularLoc, (float) light.specular.r, (float) light.specular.g, (float) light.specular.b);
			glUniform1f(lightConstantLoc, (float) light.constant);
			glUniform1f(lightLinearLoc, (float) light.linear);
			glUniform1f(lightQuadraticLoc, (float) light.quadratic);
			
			return lowestIndex;
		}
	}
	
	private boolean removePointLightI(PointLight light)
	{
		glUseProgram(shader3D);
		
		for(int i = 0; i < highestPointIndex; i += 1)
		{
			if(light != pointLights[i])
				continue;
			
			if(i == highestPointIndex - 1)
			{
				pointLights[i] = null;
				highestPointIndex -= 1;
				
				int lightConstantLoc = glGetUniformLocation(shader3D, "pointLights[" + i + "].constant");
				glUniform1f(lightConstantLoc, -1.0f);
				
				int numPointLightsLoc = glGetUniformLocation(shader3D, "numPointLights");
				glUniform1i(numPointLightsLoc, highestPointIndex);
				
				return true;
			}
			else
			{
				pointLights[i] = null;
				availablePointIndices.add(Integer.valueOf(i));
				
				int lightConstantLoc = glGetUniformLocation(shader3D, "pointLights[" + i + "].constant");
				glUniform1f(lightConstantLoc, -1.0f);
				
				return true;
			}
		}
		
		return false;
	}
	
	private boolean removePointLightI(int lightIndex)
	{
		glUseProgram(shader3D);
		
		if(lightIndex == highestPointIndex - 1)
		{
			pointLights[lightIndex] = null;
			highestPointIndex -= 1;
			
			int lightConstantLoc = glGetUniformLocation(shader3D, "pointLights[" + lightIndex + "].constant");
			glUniform1f(lightConstantLoc, -1.0f);
			
			int numPointLightsLoc = glGetUniformLocation(shader3D, "numPointLights");
			glUniform1i(numPointLightsLoc, highestPointIndex);
			
			return true;
		}
		else if(lightIndex < highestPointIndex)
		{
			pointLights[lightIndex] = null;
			availablePointIndices.add(Integer.valueOf(lightIndex));
			
			int lightConstantLoc = glGetUniformLocation(shader3D, "pointLights[" + lightIndex + "].constant");
			glUniform1f(lightConstantLoc, -1.0f);
			
			return true;
		}
		
		return false;
	}
	
	private void updatePointLightI(PointLight light)
	{
		glUseProgram(shader3D);
		
		for(int i = 0; i < highestPointIndex; i += 1)
		{
			if(pointLights[i] == light)
			{
				String lightPrefix = "pointLights[" + i + "]";
			
				int lightPositionLoc = glGetUniformLocation(shader3D, lightPrefix + ".position");
				int lightDiffuseLoc = glGetUniformLocation(shader3D, lightPrefix + ".diffuse");
				int lightSpecularLoc = glGetUniformLocation(shader3D, lightPrefix + ".specular");
				int lightConstantLoc = glGetUniformLocation(shader3D, lightPrefix + ".constant");
				int lightLinearLoc = glGetUniformLocation(shader3D, lightPrefix + ".linear");
				int lightQuadraticLoc = glGetUniformLocation(shader3D, lightPrefix + ".quadratic");
				
				glUniform3f(lightPositionLoc, light.position.x, light.position.y, light.position.z);
				glUniform3f(lightDiffuseLoc, light.diffuse.r, light.diffuse.g, light.diffuse.b);
				glUniform3f(lightSpecularLoc, light.specular.r, light.specular.g, light.specular.b);
				glUniform1f(lightConstantLoc, light.constant);
				glUniform1f(lightLinearLoc, light.linear);
				glUniform1f(lightQuadraticLoc, light.quadratic);
				
				return;
			}
		}
	}
	
	private void updatePointLightI(int lightIndex)
	{
		glUseProgram(shader3D);
		
		String lightPrefix = "pointLights[" + lightIndex + "]";
			
		int lightPositionLoc = glGetUniformLocation(shader3D, lightPrefix + ".position");
		int lightDiffuseLoc = glGetUniformLocation(shader3D, lightPrefix + ".diffuse");
		int lightSpecularLoc = glGetUniformLocation(shader3D, lightPrefix + ".specular");
		int lightConstantLoc = glGetUniformLocation(shader3D, lightPrefix + ".constant");
		int lightLinearLoc = glGetUniformLocation(shader3D, lightPrefix + ".linear");
		int lightQuadraticLoc = glGetUniformLocation(shader3D, lightPrefix + ".quadratic");
		
		PointLight light = pointLights[lightIndex];
		
		glUniform3f(lightPositionLoc, light.position.x, light.position.y, light.position.z);
		glUniform3f(lightDiffuseLoc, light.diffuse.r, light.diffuse.g, light.diffuse.b);
		glUniform3f(lightSpecularLoc, light.specular.r, light.specular.g, light.specular.b);
		glUniform1f(lightConstantLoc, light.constant);
		glUniform1f(lightLinearLoc, light.linear);
		glUniform1f(lightQuadraticLoc, light.quadratic);
	}
	
	private void clearPointLightsI()
	{	
		glUseProgram(shader3D);
	
		pointLights = new PointLight[pointLights.length];
		
		for(int i = 0; i < highestPointIndex; i += 1)
		{
			if(/*!availablePointIndices.contains(Integer.valueOf(i))*/true)
			{
				int lightConstantLoc = glGetUniformLocation(shader3D, "pointLights[" + i + "].constant");
				glUniform1f(lightConstantLoc, -1.0f);
			}
		}
		
		availablePointIndices = new ArrayList<Integer>();
		highestPointIndex = 0;
	}
	
	private int addSpotLightI(SpotLight light)
	{
		glUseProgram(shader3D);
		
		if(highestSpotIndex == spotLights.length)
		{
			return -1;
		}
		
		if(availableSpotIndices.size() == 0)
		{
			spotLights[highestSpotIndex] = light;
			
			String lightPrefix = "spotLights[" + highestSpotIndex + "]";
			
			highestSpotIndex += 1;
			
			int lightPositionLoc = glGetUniformLocation(shader3D, lightPrefix + ".position");
			int lightDirectionLoc = glGetUniformLocation(shader3D, lightPrefix + ".direction");
			int lightDiffuseLoc = glGetUniformLocation(shader3D, lightPrefix + ".diffuse");
			int lightSpecularLoc = glGetUniformLocation(shader3D, lightPrefix + ".specular");
			int lightCutoffLoc = glGetUniformLocation(shader3D, lightPrefix + ".cutoff");
			int lightOuterCutoffLoc = glGetUniformLocation(shader3D, lightPrefix + ".outerCutoff");
			int lightConstantLoc = glGetUniformLocation(shader3D, lightPrefix + ".constant");
			int lightLinearLoc = glGetUniformLocation(shader3D, lightPrefix + ".linear");
			int lightQuadraticLoc = glGetUniformLocation(shader3D, lightPrefix + ".quadratic");
			int numSpotLightsLoc = glGetUniformLocation(shader3D, "numSpotLights");
			
			glUniform3f(lightPositionLoc, light.position.x, light.position.y, light.position.z);
			glUniform3f(lightDirectionLoc, light.direction.x, light.direction.y, light.direction.z);
			glUniform3f(lightDiffuseLoc, light.diffuse.r, light.diffuse.g, light.diffuse.b);
			glUniform3f(lightSpecularLoc, light.specular.r, light.specular.g, light.specular.b);
			glUniform1f(lightCutoffLoc, light.cutoff);
			glUniform1f(lightOuterCutoffLoc, light.outerCutoff);
			glUniform1f(lightConstantLoc, light.constant);
			glUniform1f(lightLinearLoc, light.linear);
			glUniform1f(lightQuadraticLoc, light.quadratic);
			glUniform1i(numSpotLightsLoc, highestSpotIndex);
			
			return highestSpotIndex - 1;
		}
		else
		{	
			int lowestIndex = spotLights.length;
			
			for(int i = 0; i < availableSpotIndices.size(); i += 1)
			{
				lowestIndex = Math.min(lowestIndex, availableSpotIndices.get(i));
			}
			
			availableSpotIndices.remove(Integer.valueOf(lowestIndex));
			
			spotLights[lowestIndex] = light;
			
			String lightPrefix = "spotLights[" + lowestIndex + "]";
			
			int lightPositionLoc = glGetUniformLocation(shader3D, lightPrefix + ".position");
			int lightDirectionLoc = glGetUniformLocation(shader3D, lightPrefix + ".direction");
			int lightDiffuseLoc = glGetUniformLocation(shader3D, lightPrefix + ".diffuse");
			int lightSpecularLoc = glGetUniformLocation(shader3D, lightPrefix + ".specular");
			int lightCutoffLoc = glGetUniformLocation(shader3D, lightPrefix + ".cutoff");
			int lightOuterCutoffLoc = glGetUniformLocation(shader3D, lightPrefix + ".outerCutoff");
			int lightConstantLoc = glGetUniformLocation(shader3D, lightPrefix + ".constant");
			int lightLinearLoc = glGetUniformLocation(shader3D, lightPrefix + ".linear");
			int lightQuadraticLoc = glGetUniformLocation(shader3D, lightPrefix + ".quadratic");
			
			glUniform3f(lightPositionLoc, light.position.x, light.position.y, light.position.z);
			glUniform3f(lightDirectionLoc, light.direction.x, light.direction.y, light.direction.z);
			glUniform3f(lightDiffuseLoc, light.diffuse.r, light.diffuse.g, light.diffuse.b);
			glUniform3f(lightSpecularLoc, light.specular.r, light.specular.g, light.specular.b);
			glUniform1f(lightCutoffLoc, light.cutoff);
			glUniform1f(lightOuterCutoffLoc, light.outerCutoff);
			glUniform1f(lightConstantLoc, light.constant);
			glUniform1f(lightLinearLoc, light.linear);
			glUniform1f(lightQuadraticLoc, light.quadratic);
			
			return lowestIndex;
		}
	}
	
	private boolean removeSpotLightI(SpotLight light)
	{
		glUseProgram(shader3D);
		
		for(int i = 0; i < highestSpotIndex; i += 1)
		{
			if(light != spotLights[i])
				continue;
			
			if(i == highestSpotIndex - 1)
			{
				spotLights[i] = null;
				highestSpotIndex -= 1;
				
				int lightCutoffLoc = glGetUniformLocation(shader3D, "spotLights[" + i + "].cutoff");
				glUniform1f(lightCutoffLoc, -1.0f);
				
				int numSpotLightsLoc = glGetUniformLocation(shader3D, "numSpotLights");
				glUniform1i(numSpotLightsLoc, highestSpotIndex);
				
				return true;
			}
			else
			{
				spotLights[i] = null;
				availableSpotIndices.add(Integer.valueOf(i));
				
				int lightCutoffLoc = glGetUniformLocation(shader3D, "spotLights[" + i + "].cutoff");
				glUniform1f(lightCutoffLoc, -1.0f);
				
				return true;
			}
		}
		
		return false;
	}
	
	private boolean removeSpotLightI(int lightIndex)
	{
		glUseProgram(shader3D);
		
		if(lightIndex == highestSpotIndex - 1)
		{
			spotLights[lightIndex] = null;
			highestSpotIndex -= 1;
			
			int lightCutoffLoc = glGetUniformLocation(shader3D, "spotLights[" + lightIndex + "].cutoff");
			glUniform1f(lightCutoffLoc, -1.0f);
			
			int numSpotLightsLoc = glGetUniformLocation(shader3D, "numSpotLights");
			glUniform1i(numSpotLightsLoc, highestSpotIndex);
			
			return true;
		}
		else if(lightIndex < highestSpotIndex)
		{
			spotLights[lightIndex] = null;
			availableSpotIndices.add(Integer.valueOf(lightIndex));
			
			int lightCutoffLoc = glGetUniformLocation(shader3D, "spotLights[" + lightIndex + "].cutoff");
			glUniform1f(lightCutoffLoc, -1.0f);
			
			return true;
		}
		
		return false;
	}
	
	private void updateSpotLightI(SpotLight light)
	{
		glUseProgram(shader3D);
		
		for(int i = 0; i < highestSpotIndex; i += 1)
		{
			if(spotLights[i] == light)
			{
				String lightPrefix = "spotLights[" + i + "]";
			
				int lightPositionLoc = glGetUniformLocation(shader3D, lightPrefix + ".position");
				int lightDirectionLoc = glGetUniformLocation(shader3D, lightPrefix + ".direction");
				int lightDiffuseLoc = glGetUniformLocation(shader3D, lightPrefix + ".diffuse");
				int lightSpecularLoc = glGetUniformLocation(shader3D, lightPrefix + ".specular");
				int lightCutoffLoc = glGetUniformLocation(shader3D, lightPrefix + ".cutoff");
				int lightOuterCutoffLoc = glGetUniformLocation(shader3D, lightPrefix + ".outerCutoff");
				int lightConstantLoc = glGetUniformLocation(shader3D, lightPrefix + ".constant");
				int lightLinearLoc = glGetUniformLocation(shader3D, lightPrefix + ".linear");
				int lightQuadraticLoc = glGetUniformLocation(shader3D, lightPrefix + ".quadratic");
				
				glUniform3f(lightPositionLoc, (float) light.position.x, (float) light.position.y, (float) light.position.z);
				glUniform3f(lightDirectionLoc, (float) light.direction.x, (float) light.direction.y, (float) light.direction.z);
				glUniform3f(lightDiffuseLoc, (float) light.diffuse.r, (float) light.diffuse.g, (float) light.diffuse.b);
				glUniform3f(lightSpecularLoc, (float) light.specular.r, (float) light.specular.g, (float) light.specular.b);
				glUniform1f(lightCutoffLoc, (float) light.cutoff);
				glUniform1f(lightOuterCutoffLoc, (float) light.outerCutoff);
				glUniform1f(lightConstantLoc, (float) light.constant);
				glUniform1f(lightLinearLoc, (float) light.linear);
				glUniform1f(lightQuadraticLoc, (float) light.quadratic);
				
				return;
			}
		}
	}
	
	private void updateSpotLightI(int lightIndex)
	{
		glUseProgram(shader3D);
		
		String lightPrefix = "spotLights[" + lightIndex + "]";
			
		int lightPositionLoc = glGetUniformLocation(shader3D, lightPrefix + ".position");
		int lightDirectionLoc = glGetUniformLocation(shader3D, lightPrefix + ".direction");
		int lightDiffuseLoc = glGetUniformLocation(shader3D, lightPrefix + ".diffuse");
		int lightSpecularLoc = glGetUniformLocation(shader3D, lightPrefix + ".specular");
		int lightCutoffLoc = glGetUniformLocation(shader3D, lightPrefix + ".cutoff");
		int lightOuterCutoffLoc = glGetUniformLocation(shader3D, lightPrefix + ".outerCutoff");
		int lightConstantLoc = glGetUniformLocation(shader3D, lightPrefix + ".constant");
		int lightLinearLoc = glGetUniformLocation(shader3D, lightPrefix + ".linear");
		int lightQuadraticLoc = glGetUniformLocation(shader3D, lightPrefix + ".quadratic");
		
		SpotLight light = spotLights[lightIndex];
		
		glUniform3f(lightPositionLoc, (float) light.position.x, (float) light.position.y, (float) light.position.z);
		glUniform3f(lightDirectionLoc, (float) light.direction.x, (float) light.direction.y, (float) light.direction.z);
		glUniform3f(lightDiffuseLoc, (float) light.diffuse.r, (float) light.diffuse.g, (float) light.diffuse.b);
		glUniform3f(lightSpecularLoc, (float) light.specular.r, (float) light.specular.g, (float) light.specular.b);	
		glUniform1f(lightCutoffLoc, (float) light.cutoff);
		glUniform1f(lightOuterCutoffLoc, (float) light.outerCutoff);
		glUniform1f(lightConstantLoc, (float) light.constant);
		glUniform1f(lightLinearLoc, (float) light.linear);
		glUniform1f(lightQuadraticLoc, (float) light.quadratic);
	}
	
	private void setDirLightI(DirLight light)
	{
		glUseProgram(shader3D);
		
		glUniform3f(dirLightDirectionLoc, (float) light.direction.x, (float) light.direction.y, (float) light.direction.z);
		glUniform3f(dirLightDiffuseLoc, (float) light.diffuse.r, (float) light.diffuse.g, (float) light.diffuse.b);
		glUniform3f(dirLightSpecularLoc, (float) light.specular.r, (float) light.specular.g, (float) light.specular.b);
	}
	
	private void setAmbientLightI(LightColor ambient)
	{
		glUseProgram(shader3D);
		
		glUniform3f(ambientLightLoc, (float) ambient.r, (float) ambient.g, (float) ambient.b);
	}
	
	int viewLoc;
	int modelLoc;
	
	int materialDiffuseLoc;
	int materialSpecularLoc;
	int materialEmissionLoc;
	int materialShininessLoc;
	
	int dirLightDirectionLoc;
	int dirLightDiffuseLoc;
	int dirLightSpecularLoc;
	int ambientLightLoc;
	
	int viewPosLoc;
	
	int labelTransformLoc;
	int labelTextureLoc;
	
	int labelVao;
	
	float[] transformArr = new float[16];
	
	public void update()
	{	
		view = scene.camera.viewMatrix();
		view.get(viewArray);
		
		glColorMask(true, true, true, true);
		glClearColor((float) background.getRed() / 255.0f, (float) background.getGreen() / 255.0f, (float) background.getBlue() / 255.0f, 1.0f);
		glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
		
		glEnable(GL_DEPTH_TEST);
		
		glUseProgram(shader3D);
		
		glUniformMatrix4fv(viewLoc, false, viewArray);
		glUniform3f(viewPosLoc, (float) scene.camera.position.x, (float) scene.camera.position.y, (float) scene.camera.position.z);
		
		List<Model3D> models = scene.models;
		
		for(int i = 0; i < models.size(); i += 1)
		{	
			Model3D model = models.get(i);
			Map<String, Node> nodes = model.getNodes();
			
			nodes.forEach((String t, Node u) ->
			{
				glUseProgram(shader3D);
				
				Mesh mesh = u.getMesh();
				Material material = u.getMaterial();
				
				glBindVertexArray(mesh.getVAO());
				
				u.getTransform(transformArr);
				glUniformMatrix4fv(modelLoc, false, transformArr);
				
				glActiveTexture(GL_TEXTURE0);
				glBindTexture(GL_TEXTURE_2D, material.diffuse);
				glActiveTexture(GL_TEXTURE1);
				glBindTexture(GL_TEXTURE_2D, material.specular);
				glActiveTexture(GL_TEXTURE2);
				glBindTexture(GL_TEXTURE_2D, material.emission);
				glUniform1f(materialShininessLoc, material.shininess);
				
				glDrawArrays(GL_TRIANGLES, 0, mesh.elements());
				
				glBindVertexArray(0);
				glActiveTexture(GL_TEXTURE0);
			});
		}
		
		glUseProgram(shader2D);
		
		Map<Integer, List<RSLabel>> layers = scene.layers;
		
		glBindVertexArray(labelVao);
		
		glDisable(GL_DEPTH_TEST);
		
		for(int i = 0; i < layers.size(); i += 1)
		{
			List<RSLabel> layer = layers.get(i);
			
			if (layer == null) continue;
			
			for(int l = 0; l < layer.size(); l += 1)
			{
				RSLabel label = layer.get(l);
				
				glUniformMatrix4fv(labelTransformLoc, false, label.getTransformArray());
				glActiveTexture(GL_TEXTURE0);
				glBindTexture(GL_TEXTURE_2D, label.texture);
				
				glDrawElements(GL_TRIANGLES, 6, GL_UNSIGNED_INT, 0);
			}
		}
		
		glBindVertexArray(0);
		
		glfwSwapBuffers(window);
		glfwPollEvents();
	}
}
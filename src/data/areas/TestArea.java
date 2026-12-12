package data.areas;

import org.joml.*;

import graphics.*;
import graphics.models.*;
import graphics.gui.*;
import graphics.lights.*;

import game.*;
import game.two.*;
import game.three.*;

import data.entities.ships.TestEnemy;

import static org.lwjgl.glfw.GLFW.*;

import static game.Game.*;

public class TestArea extends Area
{
	public TestArea()
	{
		super(new Player(new Vector3f(0.0f, 0.0f, -15.0f)), 50, 50, 50);
		
		player.start();
		
		scene.addModel(player.getModel());
		
		TestEnemy te = new TestEnemy(new Vector3f(0.0f, 0.0f, 17.5f + scroll));
		te.start();
		ships.add(te);
		scene.addModel(te.getModel());
	}
	
	@Override
	public void updateScore(int score){}
	
	@Override
	public void updateLogic(double dt)
	{
		
	}
	
	@Override
	public void processInput(int key)
	{
		if(key == GLFW_KEY_W)
		{
			if (state == State.TWO) player.forward();
			else if (state == State.THREE) player.up();
		}
		if(key == GLFW_KEY_S)
		{
			if (state == State.TWO) player.backward();
			else if (state == State.THREE) player.down();
		}
		if(key == GLFW_KEY_D)
		{
			if (state != State.CUTSCENE) player.right();
		}
		if(key == GLFW_KEY_A)
		{
			if (state != State.CUTSCENE) player.left();
		}
		if(key == GLFW_KEY_SPACE)
		{
			if (state != State.CUTSCENE) player.shoot();
		}
		if(key == GLFW_KEY_1)
		{
			state = State.CUTSCENE;
		}
		if(key == GLFW_KEY_2)
		{
			state = State.TWO;
		}
		if(key == GLFW_KEY_3)
		{
			state = State.THREE;
		}
	}
}
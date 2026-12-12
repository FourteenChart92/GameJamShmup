package data.areas;

import org.joml.*;

import graphics.*;
import graphics.models.*;
import graphics.gui.*;
import graphics.lights.*;

import game.*;
import game.two.*;
import game.three.*;

import data.entities.ships.*;

import static org.lwjgl.glfw.GLFW.*;

import static game.Game.*;

public class TestArea extends Area
{
	public TestArea()
	{
		super(new Player(new Vector3f(0.0f, 0.0f, -15.0f)), 50, 50, 50);
		player.start();
		scene.addModel(player.getModel());
		
		scrollSpeed = 1.0f;
	}
	
	@Override
	public void updateScore(int score){}
	
	@Override
	public void updateLogic(double dt)
	{
		switch (spawnIndex) {
			
			case 0:
				if (scroll >= 2.0f) {
					IntroPopcorn ip = new IntroPopcorn(new Vector3f(15.0f, 15.0f, 15.0f), true);
					ip.start();
					ships.add(ip);
					scene.addModel(ip.getModel());
					spawnIndex++;
				}
				break;
			
			case 1:
				if (scroll >= 2.5f) {
					IntroPopcorn ip = new IntroPopcorn(new Vector3f(15.0f, 15.0f, 15.0f), true);
					ip.start();
					ships.add(ip);
					scene.addModel(ip.getModel());
					spawnIndex++;
				}
				break;
			
			case 2:
				if (scroll >= 3.0f) {
					IntroPopcorn ip = new IntroPopcorn(new Vector3f(15.0f, 15.0f, 15.0f), true);
					ip.start();
					ships.add(ip);
					scene.addModel(ip.getModel());
					spawnIndex++;
				}
				break;
			
			case 3:
				if (scroll >= 4.0f) {
					IntroPopcorn ip = new IntroPopcorn(new Vector3f(-15.0f, 15.0f, 15.0f), false);
					ip.start();
					ships.add(ip);
					scene.addModel(ip.getModel());
					spawnIndex++;
				}
				break;
			
			case 4:
				if (scroll >= 4.5f) {
					IntroPopcorn ip = new IntroPopcorn(new Vector3f(-15.0f, 15.0f, 15.0f), false);
					ip.start();
					ships.add(ip);
					scene.addModel(ip.getModel());
					spawnIndex++;
				}
				break;
			
			case 5:
				if (scroll >= 5.0f) {
					IntroPopcorn ip = new IntroPopcorn(new Vector3f(-15.0f, 15.0f, 15.0f), false);
					ip.start();
					ships.add(ip);
					scene.addModel(ip.getModel());
					spawnIndex++;
				}
				break;
			
			case 6:
				break;
			
			default:
				System.out.println("TestArea instance: unknown spawnIndex value in updateLogic(): " + spawnIndex);
			
		}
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
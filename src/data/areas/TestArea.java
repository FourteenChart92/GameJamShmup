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

import java.util.Random;

import static org.lwjgl.glfw.GLFW.*;

import static game.Game.*;
import static game.STGTools.*;

public class TestArea extends Area
{
	Random ran;
	float timer;
	
	public TestArea()
	{
		super(new Player(new Vector3f(0.0f, 0.0f, -15.0f)), 100, 500, 200);
		player.start();
		
		scroll = 0.0f;
		spawnIndex = 0;
		scrollSpeed = 1.0f;
		ran = new Random();
	}
	
	@Override
	public void updateScore(int score){}
	
	@Override
	public void updateLogic(double dt)
	{
		switch (spawnIndex) {
			
			case 0:
				if (scroll >= 2.0f) {
					ship(new IntroPopcorn(new Vector3f(15.0f, 15.0f, 15.0f), true));
					spawnIndex++;
				}
				break;
			
			case 1:
				if (scroll >= 2.5f) {
					ship(new IntroPopcorn(new Vector3f(15.0f, 15.0f, 15.0f), true));
					spawnIndex++;
				}
				break;
			
			case 2:
				if (scroll >= 3.0f) {
					ship(new IntroPopcorn(new Vector3f(15.0f, 15.0f, 15.0f), true));
					spawnIndex++;
				}
				break;
			
			case 3:
				if (scroll >= 4.0f) {
					ship(new IntroPopcorn(new Vector3f(-15.0f, 15.0f, 15.0f), false));
					spawnIndex++;
				}
				break;
			
			case 4:
				if (scroll >= 4.5f) {
					ship(new IntroPopcorn(new Vector3f(-15.0f, 15.0f, 15.0f), false));
					spawnIndex++;
				}
				break;
			
			case 5:
				if (scroll >= 5.0f) {
					ship(new IntroPopcorn(new Vector3f(-15.0f, 15.0f, 15.0f), false));
					spawnIndex++;
				}
				break;
			
			case 6:
				if (scroll >= 8.0f) {
					ship(new BigLaserGuy(new Vector3f(0.0f, -5.0f, 15.0f)));
					timer = -2.5f;
					spawnIndex++;
				}
				break;
			
			case 7:
				if (scroll >= 15.0f) {
					spawnIndex++;
				} else {
					timer += dt;
					if (timer >= 0.25f) {
						timer -= 0.25f;
						ship(new SwarmPopcorn(new Vector3f((ran.nextFloat() * 50) - 25, (ran.nextFloat() * 28) - 14, 17.5f + scroll)));
					}
				}
				break;
			
			case 8:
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
package game;

import java.util.Map;
import java.util.HashMap;

import graphics.*;
import graphics.models.*;
import graphics.lights.*;
import graphics.gui.*;

import game.two.*;
import game.three.*;

public abstract class Area
{
	EntityList enemies;
	EntityList projectiles;
	EntityList playerProjectiles;
	State state;
	
	public enum State
	{
		TWO,
		THREE
	}
	
	public Area(/*shit I don't actually know what constructors to put yet*/)
	{
		enemies = new EntityList(150);
		projectiles = new EntityList(500);
		playerProjectiles = new EntityList(100);
	}
	
	public void update(double dt)
	{
		
	}
	
	public void updateCollision(double dt)
	{
		
	}
}
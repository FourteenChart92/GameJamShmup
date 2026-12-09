package game;

import java.util.Map;
import java.util.HashMap;

import graphics.*;
import graphics.models.*;
import graphics.lights.*;
import graphics.gui.*;

import game.two.*;
import game.three.*;

import static game.Game.*;

public abstract class Area
{
	Map<Float, Entity> entitiesToLoad;
	
	EntityList ships;
	EntityList projectiles;
	EntityList playerProjectiles;
	Player player;
	float scroll;
	float scrollSpeed;
	int rank;
	
	public enum State
	{
		TWO,
		THREE
	}
	
	State state;
	
	public Area(Player player, int numShips, int numProjectiles, int numPlayerProjectiles)
	{
		ships = new EntityList(numShips);
		projectiles = new EntityList(numProjectiles);
		playerProjectiles = new EntityList(numPlayerProjectiles);
	}
	
	public void update(double dt)
	{
		scroll += scrollSpeed * dt;
		
		updateLogic(dt);
		updateCollision(dt);
	}
	
	public void updateCollision(double dt)
	{
		player.update(dt);
		
		for(int i = 0; i < projectiles.size(); i += 1)
		{
			Projectile p = (Projectile) projectiles.get(i);
			
			if (p == null) continue;
			
			if(!p.isAlive())
			{
				if(!p.indexFreed)
				{
					scene().removeModel(p.getModel());
					projectiles.addAvailableIndex(i);
					p.indexFreed = true;
				}
				
				continue;
			}
			
			p.update(dt);
			
			if(state == State.TWO)
			{
				Entity2D p2d = p.get2D();
				
				if(p2d.onLevel && p2d.colliding(player.get2D()))
				{
					p.collidedShip();
					player.takeDamage(p.damage);
				}
			}
			else if(state == State.THREE)
			{
				Entity3D p3d = p.get3D();
				
				if(p3d.colliding(player.get3D()))
				{
					p.collidedShip();
					player.takeDamage(p.damage);
				}
			}
			
			if(p.pos.z < scroll - 25.0f)
			{
				p.stop();
			}
		}
		
		for(int i = 0; i < ships.size(); i += 1)
		{
			Ship s = (Ship) ships.get(i);
			
			if (s == null) continue;
			
			if(!s.isAlive())
			{
				if(!s.indexFreed)
				{
					scene.removeModel(s.getModel());
					ships.addAvailableIndex(i);
					s.indexFreed = false;
				}
				
				continue;
			}
			
			if(state == State.TWO)
			{
				Entity2D s2d = s.get2D();
				
				if(s2d.onLevel && s2d.colliding(player.get2D()))
				{
					player.takeDamage(100);
				}
			}
			else if(state == State.THREE)
			{
				Entity3D s3d = s.get3D();
				
				if(s3d.colliding(player.get3D()))
				{
					player.takeDamage(100);
				}
			}
			
			if(s.pos.z < scroll - 25.0f)
			{
				s.stop();
			}
		}
		
		for(int i = 0; i < playerProjectiles.size(); i += 1)
		{
			Projectile p = (Projectile) playerProjectiles.get(i);
			
			if (p == null) continue;
			
			if(!p.isAlive())
			{
				if(!p.indexFreed)
				{
					scene().removeModel(p.getModel());
					playerProjectiles.addAvailableIndex(i);
					p.indexFreed = true;
				}
				
				continue;
			}
			
			p.update(dt);
			
			for(int ii = 0; ii < ships.size(); ii += 1)
			{
				Ship s = (Ship) ships.get(ii);
				
				if (s == null) continue;
				
				if(!s.isAlive())
				{
					if(!s.indexFreed)
					{
						scene().removeModel(p.getModel());
						ships.addAvailableIndex(ii);
						s.indexFreed = true;
					}
					
					continue;
				}
				
				if(state == State.TWO)
				{
					Entity2D p2d = p.get2D();
					Entity2D s2d = s.get2D();
					
					if(s2d.onLevel && p2d.colliding(s2d))
					{
						p.collidedShip();
						s.takeDamage(p.damage);
						
						if(s.health <= 0)
						{
							updateScore(s.getScore());
						}
						else
						{
							updateScore(10);
						}
					}
				}
				else if(state == State.THREE)
				{
					Entity3D p3d = p.get3D();
					Entity3D s3d = s.get3D();
					
					if(p3d.colliding(s3d))
					{
						p.collidedShip();
						s.takeDamage(p.damage);
						
						if(s.health <= 0)
						{
							updateScore(s.getScore());
						}
						else
						{
							updateScore(10);
						}
					}
				}
			}
			
			if(p.pos.z > scroll + 25.0f)
			{
				p.stop();
			}
		}
	}
	
	public abstract void updateScore(int deltaScore);
	
	public abstract void updateLogic(double dt);
}
package game;

import org.joml.*;

import graphics.models.*;

import game.two.*;
import game.three.*;

import static game.Game.*;

public abstract class Entity
{
	protected boolean indexFreed;
	protected boolean isAlive;
	protected boolean dying;
	protected double timeLeft;
	protected Model3D model;
	protected Vector3f pos;
	protected Vector3f rot;
	protected Path path;
	
	protected Entity2D entity2d;
	protected Entity3D entity3d;
	
	public Entity(Entity2D entity2d, Entity3D entity3d, Model3D model, Path path)
	{
		this.entity2d = entity2d;
		this.entity3d = entity3d;
		this.model = model;
		this.path = path;
		
		pos = new Vector3f(0.0f);
		rot = new Vector3f(0.0f);
		indexFreed = false;
		dying = false;
		timeLeft = 0.0;
	}
	
	public void start() 
	{
		isAlive = true;
		scene().addModel(model);
	}
	
	public void stop()
	{
		isAlive = false;
		scene().removeModel(model);
	}
	
	public boolean isAlive() { return isAlive; }
	
	public Model3D getModel() { return model; }
	
	public Vector3f getPos() { return pos; }
	
	public Entity2D get2D() { return entity2d; }
	
	public Entity3D get3D() { return entity3d; }
	
	public void setPath(Path path) { this.path = path; }
	
	public void update(double dt)
	{
		if (!isAlive) return;
		
		if(!dying)
		{
			updateLogic(dt);
			
			path.getTime(pos, rot, dt);
			path.updateT(dt);
			
			entity2d.updatePos(pos, rot);
			entity3d.updatePos(pos, rot);
		}
		else if(timeLeft > 0)
		{
			timeLeft -= dt;
		}
		else if(timeLeft <= 0)
		{
			stop();
		}
		
		model.update(dt);
	}
	
	public abstract void updateLogic(double dt);
}
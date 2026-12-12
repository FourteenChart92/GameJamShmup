package data.entities.ships;

import org.joml.*;

import graphics.models.*;

import game.*;
import game.two.*;
import game.three.*;

import data.entities.projectiles.*;

import java.lang.Math;

import static game.Game.*;
import static game.BulletTools.*;

public class TestEnemy extends Ship {
	
	float lifeTime;
	
	public TestEnemy(Vector3f initPos) {
		
		super(null, null, null, null, 100);
		
		this.pos = initPos;
		
		Vector2f pos2d = new Vector2f(pos.x, pos.z);
		entity2d = new Entity2D(pos2d, new Hitbox2D(pos2d, 0.0f, 1.0f, 1.0f));
		entity3d = new Entity3D(pos, new Hitbox3D(pos, rot, 1.0f, 1.0f, 1.0f));
		
		model = decoder().importModel("chihirofujisaki/chihirofujisaki.rsr");
		model.setAnimation(new EnemyAnimation(this.pos));
		
		path = new EnemyPath();
		
	}
	
	@Override
	public void updateLogic(double dt) {
		
		lifeTime += (float) dt;
		
		if (lifeTime > 1.0f) {
			lifeTime = 0.0f;
			
			bullet(
				new Vector3f(pos),
				pointTo(pos, player().getPos()),
				25.0f, BulletType.TEST_BULLET
			);
		}
		
	}
	
}

class EnemyPath extends Path {
	
	@Override
	public void getTime(Vector3f pos, Vector3f rot, double dt) {
		
		if (getT() < 1.0) {
			
			pos.z -= (1.0 - getT()) * 20 * dt;
			
		} else if (getT() < 3.0) {} else if (pos.z > 30.0) {pos.z = -100;} else {
			
			pos.z += (getT() - 3.0) * 20 * dt;
			
		}
		
	}
	
}

class EnemyAnimation extends Animation {
	
	Vector3f pos;
	
	public EnemyAnimation(Vector3f pos) {
		super(null, Double.MAX_VALUE);
		this.pos = pos;
	}
	
	@Override
	public Matrix4f getTransform(String name) {
		
		if (name.equals("body"))
			return new Matrix4f().translate(pos).scale(0.025f, 0.025f, 0.025f);
		
		return new Matrix4f();
		
	}
	
}
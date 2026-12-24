#ifndef __OBSTACLE__
#define __OBSTACLE__

class Obstacle{
private:
    bool orphelin;
public:
    Obstacle() : orphelin(true) {}
    Obstacle(const Obstacle&) = delete;
    Obstacle(Obstacle&&) = delete;
    Obstacle& operator=(const Obstacle&) = delete;
    Obstacle& operator=(Obstacle&&) = delete;
    virtual ~Obstacle() {}
    virtual void recoitPalet() = 0;
    bool estOrphelin() const { return orphelin; }
    void adopter() { orphelin = false; }
};

#endif
